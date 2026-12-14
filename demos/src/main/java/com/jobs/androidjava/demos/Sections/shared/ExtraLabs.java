package com.jobs.androidjava.demos;

import android.animation.ValueAnimator;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.pdf.PdfDocument;
import android.graphics.pdf.PdfRenderer;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.util.HashMap;
import java.util.Random;

final class ExtraLabs {
    static final String[] IDS = {
        "TaskCenterComponentDemoVC", "JobsMultiTimerTableDemoVC", "LuckyWheelDemoVC", "RedPacketRainDemoVC",
        "JobsLabelRotationDemoVC", "SphereDemoVC", "IrregularButtonDemoVC", "JobsDockingScrollDemoVC",
        "QRCodeDemoVC", "PDFDemoVC"
    };

    private ExtraLabs() {}

    static void render(DemoPanel panel, String id) {
        switch (id) {
            case "TaskCenterComponentDemoVC" -> tasks(panel);
            case "JobsMultiTimerTableDemoVC" -> timers(panel);
            case "LuckyWheelDemoVC" -> wheel(panel);
            case "RedPacketRainDemoVC" -> rain(panel);
            case "JobsLabelRotationDemoVC" -> rotation(panel);
            case "SphereDemoVC" -> sphere(panel);
            case "IrregularButtonDemoVC" -> hitTest(panel);
            case "JobsDockingScrollDemoVC" -> dock(panel);
            case "QRCodeDemoVC" -> barcode(panel);
            case "PDFDemoVC" -> document(panel);
            default -> throw new IllegalArgumentException(id);
        }
    }

    private static void tasks(DemoPanel panel) {
        Handler handler = new Handler(Looper.getMainLooper());
        TextView count = panel.text("心跳 0");
        TextView log = panel.caption("等待任务");
        panel.add(count);
        int[] beats = {0};
        int[] jobsRemaining = {0};
        boolean[] enabled = {false};
        Runnable heartbeat = new Runnable() {
            @Override public void run() {
                if (!enabled[0]) return;
                count.setText("心跳 " + ++beats[0]);
                handler.postDelayed(this, 1000);
            }
        };
        Runnable burst = new Runnable() {
            @Override public void run() {
                if (jobsRemaining[0] == 0) return;
                int completed = 4 - jobsRemaining[0]--;
                log.setText("批次已执行 " + completed + "/3");
                if (jobsRemaining[0] != 0) handler.postDelayed(this, 350);
            }
        };
        panel.action("开始心跳", () -> {
            if (enabled[0]) return;
            enabled[0] = true;
            handler.post(heartbeat);
        });
        panel.action("暂停心跳", () -> {
            enabled[0] = false;
            handler.removeCallbacks(heartbeat);
        });
        panel.action("调度 3 次任务", () -> {
            handler.removeCallbacks(burst);
            jobsRemaining[0] = 3;
            log.setText("已调度");
            handler.postDelayed(burst, 350);
        });
        panel.action("取消批次任务", () -> {
            jobsRemaining[0] = 0;
            handler.removeCallbacks(burst);
            log.setText("已取消");
        });
        panel.add(log);
        panel.cleanup(() -> handler.removeCallbacksAndMessages(null));
    }

    private static void timers(DemoPanel panel) {
        Handler handler = new Handler(Looper.getMainLooper());
        TextView[] displays = new TextView[60];
        long[] deadlines = new long[displays.length];
        Runnable update = new Runnable() {
            @Override public void run() {
                long now = SystemClock.elapsedRealtime();
                for (int index = 0; index < displays.length; index++) {
                    long left = Math.max(0, (deadlines[index] - now + 999) / 1000);
                    displays[index].setText(String.format(Locale.ROOT, "第 %02d 项    %02d 秒", index + 1, left));
                }
                handler.postDelayed(this, 250);
            }
        };
        Runnable restart = () -> {
            long now = SystemClock.elapsedRealtime();
            for (int i = 0; i < deadlines.length; i++) deadlines[i] = now + (10L + i) * 1000L;
        };
        panel.action("重置全部倒计时", restart);
        for (int i = 0; i < displays.length; i++) {
            displays[i] = panel.text("");
            panel.add(displays[i]);
        }
        restart.run();
        update.run();
        panel.cleanup(() -> handler.removeCallbacks(update));
    }

    private abstract static class Graphic extends View {
        final DemoPanel panel;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Graphic(DemoPanel panel, String description) {
            super(panel.activity);
            this.panel = panel;
            setContentDescription(description);
        }

        final void label(Canvas canvas, String text, float x, float y, float size, int color) {
            paint.setColor(color);
            paint.setTextSize(panel.ui.dp(size));
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(text, x, y, paint);
        }

        @Override public boolean performClick() {
            super.performClick();
            return true;
        }
    }

    private static void display(DemoPanel panel, View view, int heightDp) {
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, panel.ui.dp(heightDp)));
        panel.add(view);
    }

    private static void wheel(DemoPanel panel) {
        String[] choices = {"学习", "休息", "运动", "读书", "听歌", "继续"};
        int[] colors = {0xff2e5ea5, 0xff705198, 0xff954270, 0xffa7592b, 0xff336e52, 0xff265e76};
        TextView result = panel.text("点选扇区，或转动轮盘");
        float[] angle = {0};
        ValueAnimator[] motion = {null};
        Runnable selected = () -> {
            int index = Math.floorMod((int) Math.floor((-90 - angle[0]) / 60f), choices.length);
            result.setText("当前结果  " + choices[index]);
        };
        Graphic wheel = new Graphic(panel, "可拖动六格轮盘") {
            float initialAngle;
            float initialFinger;
            float x;
            float y;
            @Override protected void onDraw(Canvas canvas) {
                float radius = Math.min(getWidth(), getHeight()) * .43f;
                float cx = getWidth() / 2f;
                float cy = getHeight() / 2f;
                RectF bounds = new RectF(cx - radius, cy - radius, cx + radius, cy + radius);
                for (int i = 0; i < choices.length; i++) {
                    float start = angle[0] + i * 60;
                    paint.setColor(colors[i]);
                    canvas.drawArc(bounds, start, 60, true, paint);
                    double center = Math.toRadians(start + 30);
                    label(canvas, choices[i], cx + (float) Math.cos(center) * radius * .63f,
                            cy + (float) Math.sin(center) * radius * .63f + panel.ui.dp(4), 14, Color.WHITE);
                }
                paint.setColor(panel.ui.text);
                canvas.drawCircle(cx, cy - radius - panel.ui.dp(8), panel.ui.dp(5), paint);
            }
            private float direction(MotionEvent e) {
                return (float) Math.toDegrees(Math.atan2(e.getY() - getHeight()/2f, e.getX() - getWidth()/2f));
            }
            @Override public boolean onTouchEvent(MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN -> {
                        if (motion[0] != null) motion[0].cancel();
                        getParent().requestDisallowInterceptTouchEvent(true);
                        x = e.getX();
                        y = e.getY();
                        initialFinger = direction(e);
                        initialAngle = angle[0];
                    }
                    case MotionEvent.ACTION_MOVE -> angle[0] = initialAngle + direction(e) - initialFinger;
                    case MotionEvent.ACTION_UP -> {
                        if (Math.hypot(e.getX() - x, e.getY() - y) < panel.ui.dp(6)) {
                            int picked = (int) Math.floor((direction(e) - angle[0]) / 60f);
                            angle[0] = -120 - picked * 60;
                            performClick();
                        }
                        selected.run();
                    }
                    default -> { }
                }
                invalidate();
                return true;
            }
        };
        display(panel, wheel, 292);
        panel.add(result);
        panel.action("转动轮盘", () -> {
            if (motion[0] != null) motion[0].cancel();
            motion[0] = ValueAnimator.ofFloat(angle[0], angle[0] + 1080 + new Random().nextInt(360));
            motion[0].setDuration(3100);
            motion[0].setInterpolator(new DecelerateInterpolator(1.8f));
            motion[0].addUpdateListener(animator -> {
                angle[0] = (float) animator.getAnimatedValue();
                wheel.invalidate();
                selected.run();
            });
            motion[0].start();
        });
        panel.action("停止", () -> {
            if (motion[0] != null) motion[0].cancel();
            selected.run();
        });
        panel.cleanup(() -> { if (motion[0] != null) motion[0].cancel(); });
    }

    private static final class Packet {
        final float x;
        final long start;
        Packet(float x, long start) { this.x = x; this.start = start; }
    }

    private static void rain(DemoPanel panel) {
        Handler handler = new Handler(Looper.getMainLooper());
        ArrayList<Packet> packets = new ArrayList<>();
        Random random = new Random();
        TextView tally = panel.text("已接到 0 个");
        int[] caught = {0};
        boolean[] active = {false};
        long[] next = {0};
        Graphic scene = new Graphic(panel, "点取落下的红包") {
            private float vertical(Packet packet, long time) {
                return (time - packet.start) / 2450f * getHeight();
            }
            @Override protected void onDraw(Canvas canvas) {
                canvas.drawColor(panel.ui.surface);
                long time = SystemClock.elapsedRealtime();
                for (Packet packet : packets) {
                    float x = packet.x * getWidth();
                    float y = vertical(packet, time);
                    paint.setColor(0xffae2939);
                    float half = panel.ui.dp(17);
                    canvas.drawRoundRect(x - half, y - half, x + half, y + half, half / 3, half / 3, paint);
                    label(canvas, "福", x, y + panel.ui.dp(5), 15, Color.WHITE);
                }
            }
            @Override public boolean onTouchEvent(MotionEvent event) {
                if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                    long time = SystemClock.elapsedRealtime();
                    for (int i = packets.size() - 1; i >= 0; i--) {
                        Packet packet = packets.get(i);
                        if (Math.hypot(event.getX() - packet.x * getWidth(), event.getY() - vertical(packet, time)) > panel.ui.dp(27)) continue;
                        packets.remove(i);
                        tally.setText("已接到 " + ++caught[0] + " 个");
                        performClick();
                        break;
                    }
                }
                return true;
            }
        };
        Runnable animation = new Runnable() {
            @Override public void run() {
                long time = SystemClock.elapsedRealtime();
                if (active[0] && next[0] <= time) {
                    packets.add(new Packet(.12f + random.nextFloat() * .76f, time));
                    next[0] = time + 350;
                }
                packets.removeIf(packet -> time - packet.start > 2600);
                scene.invalidate();
                if (active[0] || !packets.isEmpty()) handler.postDelayed(this, 24);
            }
        };
        panel.add(tally);
        display(panel, scene, 288);
        panel.action("开始红包雨", () -> {
            if (active[0]) return;
            handler.removeCallbacks(animation);
            packets.clear();
            caught[0] = 0;
            tally.setText("已接到 0 个");
            active[0] = true;
            next[0] = 0;
            animation.run();
        });
        panel.action("停止生成", () -> active[0] = false);
        panel.cleanup(() -> handler.removeCallbacks(animation));
    }

    private static void rotation(DemoPanel panel) {
        EditText input = panel.field("输入文字", "Jobs");
        panel.add(input);
        TextView sample = panel.text("Jobs");
        sample.setTextSize(23);
        sample.setGravity(Gravity.CENTER);
        display(panel, sample, 160);
        for (int degrees : new int[]{0, 90, 180, 270}) {
            panel.action(degrees + "°", () -> {
                sample.setText(input.getText());
                sample.animate().rotation(degrees).setDuration(240).start();
            });
        }
        panel.cleanup(() -> sample.animate().cancel());
    }

    private static final class Dot {
        final int index;
        final float x;
        final float y;
        final float depth;
        Dot(int index, float x, float y, float depth) {
            this.index = index;
            this.x = x;
            this.y = y;
            this.depth = depth;
        }
    }

    private static void sphere(DemoPanel panel) {
        TextView selection = panel.text("拖动球面，点选标签");
        float[] rotation = {0, 0};
        Graphic scene = new Graphic(panel, "可拖动的三维标签球") {
            final ArrayList<Dot> dots = new ArrayList<>();
            float x;
            float y;
            float travel;
            @Override protected void onDraw(Canvas canvas) {
                dots.clear();
                float radius = Math.min(getHeight(), getWidth()) * .37f;
                for (int i = 0; i < 20; i++) {
                    double a = Math.PI * (3 - Math.sqrt(5)) * i + rotation[0];
                    double latitude = 1 - 2 * (i + .5) / 20;
                    double ring = Math.sqrt(1 - latitude * latitude);
                    double depth = ring * Math.sin(a);
                    float vertical = (float) (latitude * Math.cos(rotation[1]) - depth * Math.sin(rotation[1]));
                    float z = (float) (depth * Math.cos(rotation[1]) + latitude * Math.sin(rotation[1]));
                    dots.add(new Dot(i, getWidth()/2f + (float)(ring * Math.cos(a)) * radius,
                            getHeight()/2f + vertical * radius, z));
                }
                dots.sort(Comparator.comparingDouble(dot -> dot.depth));
                for (Dot dot : dots) {
                    boolean front = dot.depth > -.1;
                    paint.setColor(front ? panel.ui.accent : panel.ui.border);
                    canvas.drawCircle(dot.x, dot.y, panel.ui.dp(front ? 17 : 12), paint);
                    label(canvas, String.valueOf(dot.index + 1), dot.x, dot.y + panel.ui.dp(5),
                            front ? 13 : 10, front ? panel.ui.onAccent : panel.ui.muted);
                }
            }
            @Override public boolean onTouchEvent(MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN -> {
                        getParent().requestDisallowInterceptTouchEvent(true);
                        x = event.getX();
                        y = event.getY();
                        travel = 0;
                    }
                    case MotionEvent.ACTION_MOVE -> {
                        float dx = event.getX() - x;
                        float dy = event.getY() - y;
                        rotation[0] += dx / panel.ui.dp(75);
                        rotation[1] += dy / panel.ui.dp(75);
                        x = event.getX();
                        y = event.getY();
                        travel += Math.abs(dx) + Math.abs(dy);
                        invalidate();
                    }
                    case MotionEvent.ACTION_UP -> {
                        if (travel > panel.ui.dp(8)) break;
                        for (int i = dots.size() - 1; i >= 0; i--) {
                            Dot dot = dots.get(i);
                            if (Math.hypot(event.getX() - dot.x, event.getY() - dot.y) <= panel.ui.dp(20)) {
                                selection.setText("已选标签 " + (dot.index + 1));
                                performClick();
                                break;
                            }
                        }
                    }
                    default -> { }
                }
                return true;
            }
        };
        display(panel, scene, 288);
        panel.add(selection);
    }

    private static void hitTest(DemoPanel panel) {
        TextView status = panel.text("点按图形或外侧空白");
        int[] hits = {0};
        Graphic stage = new Graphic(panel, "菱形按钮") {
            final Path outline = new Path();
            final Region hit = new Region();
            @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
                outline.reset();
                outline.moveTo(w / 2f, h * .10f);
                outline.lineTo(w * .84f, h / 2f);
                outline.lineTo(w / 2f, h * .90f);
                outline.lineTo(w * .16f, h / 2f);
                outline.close();
                hit.setPath(outline, new Region(0, 0, w, h));
            }
            @Override protected void onDraw(Canvas canvas) {
                paint.setColor(panel.ui.accent);
                canvas.drawPath(outline, paint);
                label(canvas, "点我", getWidth()/2f, getHeight()/2f + panel.ui.dp(6), 18, panel.ui.onAccent);
            }
            @Override public boolean performClick() {
                status.setText("命中 " + ++hits[0] + " 次");
                return super.performClick();
            }
            @Override public boolean onTouchEvent(MotionEvent event) {
                if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                    if (hit.contains((int) event.getX(), (int) event.getY())) performClick();
                    else status.setText("未命中");
                }
                return true;
            }
        };
        stage.setClickable(true);
        stage.setFocusable(true);
        display(panel, stage, 220);
        panel.add(status);
    }

    private static void dock(DemoPanel panel) {
        FrameLayout track = new FrameLayout(panel.activity);
        track.setBackgroundColor(panel.ui.surface);
        TextView handle = panel.text("拖动吸附");
        handle.setGravity(Gravity.CENTER);
        handle.setTextColor(panel.ui.onAccent);
        handle.setBackgroundColor(panel.ui.accent);
        track.addView(handle, new FrameLayout.LayoutParams(-1, panel.ui.dp(54)));
        float[] start = {0, 0};
        handle.setOnTouchListener((view, event) -> {
            float max = Math.max(0, track.getHeight() - handle.getHeight());
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> {
                    track.getParent().requestDisallowInterceptTouchEvent(true);
                    handle.animate().cancel();
                    start[0] = event.getRawY();
                    start[1] = handle.getTranslationY();
                }
                case MotionEvent.ACTION_MOVE ->
                    handle.setTranslationY(Math.max(0, Math.min(max, start[1] + event.getRawY() - start[0])));
                case MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    handle.animate().translationY(handle.getTranslationY() > max / 2 ? max : 0).setDuration(200).start();
                    handle.performClick();
                }
                default -> { }
            }
            return true;
        });
        display(panel, track, 240);
        panel.action("吸附顶部", () -> handle.animate().translationY(0).setDuration(200).start());
        panel.action("吸附底部", () ->
                handle.animate().translationY(track.getHeight() - handle.getHeight()).setDuration(200).start());
        panel.cleanup(() -> handle.animate().cancel());
    }

    private static void barcode(DemoPanel panel) {
        symbol(panel, "https://jobs.dev/hello", BarcodeFormat.QR_CODE, false);
        symbol(panel, "https://www.google.com", BarcodeFormat.QR_CODE, true);
        symbol(panel, "JOBS-2025-10-18", BarcodeFormat.CODE_128, false);
    }

    private static void symbol(DemoPanel panel, String value, BarcodeFormat format, boolean withLogo) {
        boolean qr = format == BarcodeFormat.QR_CODE;
        try {
            HashMap<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.MARGIN, qr ? 4 : 20);
            if (qr) hints.put(EncodeHintType.ERROR_CORRECTION, withLogo ? ErrorCorrectionLevel.H : ErrorCorrectionLevel.M);
            BitMatrix matrix = new MultiFormatWriter().encode(value, format, qr ? 360 : 520, qr ? 360 : 164, hints);
            int width = matrix.getWidth();
            int height = matrix.getHeight();
            int[] pixels = new int[width * height];
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) pixels[y * width + x] = matrix.get(x, y) ? Color.BLACK : Color.WHITE;
            }
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
            if (withLogo) {
                Canvas canvas = new Canvas(bitmap);
                Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG);
                float center = width / 2f;
                brush.setColor(Color.WHITE);
                canvas.drawCircle(center, center, 32, brush);
                brush.setColor(0xff1864bd);
                canvas.drawCircle(center, center, 26, brush);
                brush.setColor(Color.WHITE);
                brush.setTextAlign(Paint.Align.CENTER);
                brush.setTextSize(38);
                canvas.drawText("J", center, center + 13, brush);
            }
            ImageView view = new ImageView(panel.activity);
            view.setImageBitmap(bitmap);
            view.setScaleType(ImageView.ScaleType.FIT_CENTER);
            view.setContentDescription("复制 " + value);
            view.setOnClickListener(ignored -> {
                ClipboardManager clipboard = panel.activity.getSystemService(ClipboardManager.class);
                if (clipboard != null) clipboard.setPrimaryClip(ClipData.newPlainText("Demo", value));
                Toast.makeText(panel.activity, "已复制", Toast.LENGTH_SHORT).show();
            });
            display(panel, view, qr ? 180 : 96);
            TextView title = panel.caption(withLogo ? "带中心标记的二维码" : qr ? value : "Code128 条形码");
            title.setGravity(Gravity.CENTER);
            panel.add(title);
        } catch (Exception error) {
            panel.add(panel.caption("生成图码失败"));
        }
    }

    private static File makePdf(DemoPanel panel) throws Exception {
        File file = File.createTempFile("jobs-demo-", ".pdf", panel.activity.getCacheDir());
        PdfDocument document = new PdfDocument();
        try (FileOutputStream output = new FileOutputStream(file)) {
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            for (int index = 1; index <= 2; index++) {
                PdfDocument.Page page = document.startPage(new PdfDocument.PageInfo.Builder(385, 520, index).create());
                paint.setColor(Color.BLACK);
                paint.setTextSize(23);
                page.getCanvas().drawText("Jobs Android PDF Demo", 32, 66, paint);
                paint.setTextSize(16);
                page.getCanvas().drawText("Page " + index + " of 2", 32, 105, paint);
                paint.setColor(0xff246ab0);
                page.getCanvas().drawRect(32, 138, 320, 148, paint);
                document.finishPage(page);
            }
            document.writeTo(output);
            return file;
        } catch (Exception error) {
            file.delete();
            throw error;
        } finally {
            document.close();
        }
    }

    private static void document(DemoPanel panel) {
        TextView status = panel.caption("点击加载本地 PDF");
        ImageView preview = new ImageView(panel.activity);
        preview.setContentDescription("PDF 预览");
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        PdfRenderer[] reader = {null};
        int[] page = {0};
        panel.add(status);
        Runnable paint = () -> {
            if (reader[0] == null) return;
            try (PdfRenderer.Page image = reader[0].openPage(page[0])) {
                Bitmap bitmap = Bitmap.createBitmap(image.getWidth() * 2, image.getHeight() * 2, Bitmap.Config.ARGB_8888);
                bitmap.eraseColor(Color.WHITE);
                image.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                preview.setImageBitmap(bitmap);
                status.setText("第 " + (page[0] + 1) + " 页 / " + reader[0].getPageCount());
            }
        };
        panel.action("点我加载 PDF", () -> {
            if (reader[0] == null) {
                try {
                    File file = makePdf(panel);
                    ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
                    try {
                        reader[0] = new PdfRenderer(descriptor);
                    } catch (Exception error) {
                        descriptor.close();
                        throw error;
                    } finally {
                        file.delete();
                    }
                    display(panel, preview, 340);
                } catch (Exception error) {
                    status.setText("无法打开 PDF");
                    return;
                }
            }
            paint.run();
        });
        panel.action("上一页", () -> {
            if (reader[0] == null || page[0] <= 0) return;
            page[0]--;
            paint.run();
        });
        panel.action("下一页", () -> {
            if (reader[0] == null || page[0] + 1 >= reader[0].getPageCount()) return;
            page[0]++;
            paint.run();
        });
        panel.cleanup(() -> { if (reader[0] != null) reader[0].close(); });
    }
}
