package com.jobs.androidjava.demos;

import com.jobs.clipboard.JobsClipboard;
import android.app.DatePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.util.Base64;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

final class ToolLabs {
    static final String[] IDS = {
            "JobsStringCompressionDemoVC", "JobsClipboardCueDemoVC", "JobsRandomNumberDemoVC", "SafeCodableDemoVC",
            "SnowflakeDemoVC", "PhotoAlbumDemoVC", "JobsAppJumpDemoVC", "JobsOpenDemoVC", "JobsDeviceGuardDemoVC",
            "JobsSwiftCalendarDemoVC", "BRPickerDemoVC", "LunarDemoVC", "CNIDDemoVC"
    };
    private static final byte[] ARCHIVE_MAGIC = "JobsZlib1:".getBytes(StandardCharsets.UTF_8);
    private static final int MAX_ARCHIVE = 2_000_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    static void render(DemoPanel panel, String route) {
        switch (route) {
            case "JobsStringCompressionDemoVC" -> archive(panel);
            case "JobsClipboardCueDemoVC" -> clipboard(panel);
            case "JobsRandomNumberDemoVC" -> random(panel);
            case "SafeCodableDemoVC" -> decode(panel);
            case "SnowflakeDemoVC" -> snowflake(panel);
            case "PhotoAlbumDemoVC" -> photo(panel);
            case "JobsDeviceGuardDemoVC" -> device(panel);
            case "JobsSwiftCalendarDemoVC", "BRPickerDemoVC", "LunarDemoVC" -> date(panel, route.equals("LunarDemoVC"));
            case "CNIDDemoVC" -> identity(panel);
            default -> launch(panel, route.equals("JobsAppJumpDemoVC"));
        }
    }

    private static void archive(DemoPanel panel) {
        EditText plain = panel.field("待压缩字符串", panel.t("这是一个需要压缩的字符串"));
        EditText encoded = panel.field("Base64 归档", "");
        TextView output = panel.text("");
        panel.add(panel.caption("JobsZlib1 · UTF-8 / DEFLATE / Base64"));
        panel.add(plain);
        panel.action("开始压缩", () -> {
            try {
                byte[] bytes = plain.getText().toString().getBytes(StandardCharsets.UTF_8);
                if (bytes.length > MAX_ARCHIVE) throw new IOException(panel.t("待压缩文本过长"));
                Deflater compression = new Deflater(Deflater.DEFAULT_COMPRESSION, true);
                try {
                    compression.setInput(bytes);
                    compression.finish();
                    ByteArrayOutputStream archive = new ByteArrayOutputStream();
                    archive.write(ARCHIVE_MAGIC);
                    byte[] chunk = new byte[4096];
                    while (!compression.finished()) archive.write(chunk, 0, compression.deflate(chunk));
                    encoded.setText(Base64.encodeToString(archive.toByteArray(), Base64.NO_WRAP));
                    output.setText(panel.t("已生成归档") + "\n" + bytes.length + " → " + archive.size() + " B");
                } finally {
                    compression.end();
                }
            } catch (IOException failure) {
                output.setText(failure.getMessage());
            }
        });
        panel.add(encoded);
        panel.action("开始解压", () -> {
            try {
                String value = encoded.getText().toString().trim();
                if (value.length() > MAX_ARCHIVE) throw new IOException(panel.t("归档超出示例大小上限"));
                byte[] archive = Base64.decode(value, Base64.DEFAULT);
                if (!Arrays.equals(Arrays.copyOf(archive, ARCHIVE_MAGIC.length), ARCHIVE_MAGIC)) {
                    throw new IOException(panel.t("请输入 JobsZlib1 格式的 Base64 归档。"));
                }
                Inflater decompressor = new Inflater(true);
                try {
                    decompressor.setInput(archive, ARCHIVE_MAGIC.length, archive.length - ARCHIVE_MAGIC.length);
                    ByteArrayOutputStream decoded = new ByteArrayOutputStream();
                    byte[] chunk = new byte[4096];
                    while (!decompressor.finished()) {
                        int size = decompressor.inflate(chunk);
                        if (size == 0 && !decompressor.finished()) throw new DataFormatException(panel.t("压缩数据不完整"));
                        if (decoded.size() + size > MAX_ARCHIVE) throw new IOException(panel.t("解压结果超出示例大小上限"));
                        decoded.write(chunk, 0, size);
                    }
                    if (decompressor.getRemaining() != 0) throw new DataFormatException(panel.t("压缩数据尾部无效"));
                    output.setText(StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(decoded.toByteArray())).toString());
                } finally {
                    decompressor.end();
                }
            } catch (IOException | DataFormatException | IllegalArgumentException failure) {
                output.setText(panel.t("归档读取失败") + " · " + failure.getMessage());
            }
        });
        panel.add(output);
    }

    private static void clipboard(DemoPanel panel) {
        EditText value = panel.field("复制内容", panel.t("财神到，四季发财！！！！"));
        TextView result = panel.text("");
        panel.add(value);
        panel.action("复制", () -> {
            boolean copied = JobsClipboard.copy(panel.activity, "Jobs Android Demo", value.getText());
            result.setText(panel.t(copied ? "复制成功" : "复制失败"));
        });
        panel.action("读取剪贴板", () -> {
            CharSequence data = JobsClipboard.read(panel.activity);
            result.setText(data != null ? data : panel.t("剪贴板为空"));
        });
        panel.add(result);
    }

    private static void random(DemoPanel panel) {
        int[][] limits = {{1, 19}, {0, 30}, {5, 8}, {4, 9}};
        String[] labels = {"0 < x < 20", "0 ≤ x ≤ 30", "4 < x < 9", "4 ≤ x ≤ 9"};
        TextView output = panel.text("");
        for (int i = 0; i < limits.length; i += 1) {
            int min = limits[i][0];
            int max = limits[i][1];
            String label = labels[i];
            panel.action(label, () -> {
                StringBuilder text = new StringBuilder(label).append('\n');
                for (int index = 0; index < 12; index += 1) {
                    if (index != 0) text.append(", ");
                    text.append(min + RANDOM.nextInt(max - min + 1));
                }
                output.setText(text);
            });
        }
        panel.add(output);
    }

    private static void decode(DemoPanel panel) {
        EditText input = panel.field("JSON", "{\"name\":\"Jobs\",\"age\":\"18\",\"isVIP\":\"true\",\"homepage\":\"https://developer.android.com\"}");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(4);
        TextView output = panel.text("");
        panel.add(input);
        panel.action("安全解码", () -> {
            try {
                JSONObject source = new JSONObject(input.getText().toString());
                JSONObject result = new JSONObject();
                String name = source.optString("name", panel.t("匿名"));
                result.put("name", "null".equals(name) ? panel.t("匿名") : name);
                result.put("age", source.optInt("age", 0));
                Object vip = source.opt("isVIP");
                result.put("isVIP", Boolean.TRUE.equals(vip) || "true".equalsIgnoreCase(String.valueOf(vip)) || "1".equals(String.valueOf(vip)));
                Uri uri = webAddress(source.optString("homepage"));
                result.put("homepage", uri == null ? "about:blank" : uri.toString());
                output.setText(result.toString(2));
            } catch (JSONException invalid) {
                output.setText(panel.t("JSON 格式无效") + " · " + invalid.getMessage());
            }
        });
        panel.add(output);
    }

    private static void snowflake(DemoPanel panel) {
        long epoch = 1_662_278_876_498L;
        int target = 1_000_000;
        ProgressBar progress = new ProgressBar(panel.activity, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(target);
        TextView output = panel.text("");
        Handler handler = new Handler(Looper.getMainLooper());
        int[] count = {0};
        long[] time = {-1}, sequence = {0}, last = {0}, start = {0};
        Runnable batch = new Runnable() {
            @Override public void run() {
                int end = Math.min(target, count[0] + 4000);
                while (count[0] < end) {
                    long now = System.currentTimeMillis();
                    if (now < time[0]) {
                        output.setText(panel.t("系统时钟回退，已停止生成。"));
                        return;
                    }
                    if (now == time[0] && sequence[0] == 4095) break;
                    sequence[0] = now == time[0] ? sequence[0] + 1 : 0;
                    last[0] = ((now - epoch) << 22) | (4L << 17) | (30L << 12) | sequence[0];
                    time[0] = now;
                    count[0] += 1;
                }
                progress.setProgress(count[0]);
                output.setText(count[0] + " / " + target + "\nID " + last[0]);
                if (count[0] < target) handler.postDelayed(this, 1);
                else output.append("\n" + (SystemClock.elapsedRealtime() - start[0]) + " ms");
            }
        };
        panel.action("生成 1,000,000 个 ID", () -> {
            handler.removeCallbacks(batch);
            count[0] = 0;
            start[0] = SystemClock.elapsedRealtime();
            handler.post(batch);
        });
        panel.action("停止生成", () -> {
            handler.removeCallbacks(batch);
            output.append("\n" + panel.t("已停止"));
        });
        panel.add(progress);
        panel.add(output);
        panel.cleanup(() -> handler.removeCallbacks(batch));
    }

    private static void photo(DemoPanel panel) {
        TextView output = panel.caption("尚未选择图片");
        ImageView preview = new ImageView(panel.activity);
        preview.setAdjustViewBounds(true);
        preview.setMaxHeight(panel.ui.dp(360));
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setContentDescription(panel.t("已选图片"));
        panel.action("从相册选择图片", () -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            try {
                panel.launchForResult(intent, result -> {
                    Uri uri = result == null ? null : result.getData();
                    if (uri == null) {
                        output.setText(panel.t("已取消"));
                        return;
                    }
                    try {
                        BitmapFactory.Options options = new BitmapFactory.Options();
                        options.inJustDecodeBounds = true;
                        try (InputStream image = panel.activity.getContentResolver().openInputStream(uri)) {
                            BitmapFactory.decodeStream(image, null, options);
                        }
                        options.inSampleSize = 1;
                        while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > 1440) {
                            options.inSampleSize *= 2;
                        }
                        options.inJustDecodeBounds = false;
                        try (InputStream image = panel.activity.getContentResolver().openInputStream(uri)) {
                            Bitmap bitmap = BitmapFactory.decodeStream(image, null, options);
                            if (bitmap == null) throw new IOException(panel.t("无法解析图片"));
                            preview.setImageBitmap(bitmap);
                            output.setText(bitmap.getWidth() + " × " + bitmap.getHeight());
                        }
                    } catch (IOException | SecurityException invalid) {
                        output.setText(panel.t("无法打开图片") + " · " + invalid.getMessage());
                    }
                });
            } catch (ActivityNotFoundException missing) {
                output.setText(panel.t("设备未提供图片选择器"));
            }
        });
        panel.add(output);
        panel.add(preview);
    }

    private static void launch(DemoPanel panel, boolean deepLink) {
        EditText address = panel.field("HTTPS 网址", "https://developer.android.com/");
        address.setSingleLine(true);
        address.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        panel.add(address);
        TextView status = panel.caption("");
        panel.action("在浏览器打开", () -> {
            Uri url = webAddress(address.getText().toString());
            if (url == null) {
                address.setError(panel.t("请输入完整的 HTTPS 网址。"));
                return;
            }
            view(panel, new Intent(Intent.ACTION_VIEW, url).addCategory(Intent.CATEGORY_BROWSABLE), status);
        });
        if (deepLink) panel.action("打开 Android 设置", () -> view(panel,
                new Intent(android.provider.Settings.ACTION_SETTINGS), status));
        panel.add(status);
    }

    private static void view(DemoPanel panel, Intent intent, TextView status) {
        try {
            panel.activity.startActivity(intent);
            status.setText(panel.t("已交给系统处理"));
        } catch (ActivityNotFoundException unavailable) {
            status.setText(panel.t("没有可用的应用"));
        }
    }

    private static Uri webAddress(String value) {
        Uri uri = Uri.parse(value.trim());
        return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null && uri.getUserInfo() == null ? uri : null;
    }

    private static void device(DemoPanel panel) {
        TextView status = panel.text("");
        panel.add(panel.caption("读取 Android 平台及机型公开型号。"));
        panel.action("读取设备信息", () -> status.setText("Android " + Build.VERSION.RELEASE
                + " (API " + Build.VERSION.SDK_INT + ")\n" + Build.MANUFACTURER + " " + Build.MODEL + "\n" + Build.SUPPORTED_ABIS[0]));
        panel.add(status);
    }

    private static void date(DemoPanel panel, boolean lunar) {
        LocalDate[] selected = {LocalDate.now()};
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd · EEEE", Locale.forLanguageTag(panel.locale));
        TextView output = panel.text(dateValue(panel, selected[0], format, lunar));
        panel.add(output);
        datePicker(panel, "选择年月日", () -> selected[0], value -> {
            selected[0] = value;
            output.setText(dateValue(panel, value, format, lunar));
        });
    }

    static void datePicker(DemoPanel panel, String title, Supplier<LocalDate> initial, Consumer<LocalDate> select) {
        DatePickerDialog[] active = {null};
        panel.cleanup(() -> {
            if (active[0] != null) active[0].dismiss();
        });
        panel.action(title, () -> {
            if (active[0] != null && active[0].isShowing()) return;
            LocalDate date = initial.get();
            int theme = panel.ui.dark ? android.R.style.Theme_Material_Dialog_Alert
                    : android.R.style.Theme_Material_Light_Dialog_Alert;
            DatePickerDialog dialog = new DatePickerDialog(panel.activity, theme,
                    (picker, year, month, day) -> select.accept(LocalDate.of(year, month + 1, day)),
                    date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth());
            active[0] = dialog;
            dialog.setOnDismissListener(closed -> {
                if (active[0] == closed) active[0] = null;
            });
            dialog.show();
        });
    }

    private static String dateValue(DemoPanel panel, LocalDate value, DateTimeFormatter format, boolean lunar) {
        String civil = value.format(format);
        if (!lunar) return civil;
        android.icu.util.ChineseCalendar calendar = new android.icu.util.ChineseCalendar();
        calendar.setTimeInMillis(value.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli());
        return civil + "\n" + panel.t("农历") + " " + (calendar.get(android.icu.util.Calendar.MONTH) + 1)
                + " / " + calendar.get(android.icu.util.Calendar.DAY_OF_MONTH);
    }

    private static void identity(DemoPanel panel) {
        EditText value = panel.field("18 位身份证号码", "");
        value.setSingleLine(true);
        value.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(18)});
        panel.add(panel.caption("只在当前设备执行居民身份证格式和末位校验。"));
        panel.add(value);
        TextView output = panel.text("");
        int[] weights = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
        panel.action("校验", () -> {
            String text = value.getText().toString().trim().toUpperCase(Locale.ROOT);
            if (!text.matches("[1-9][0-9]{16}[0-9X]")) {
                output.setText(panel.t("格式无效"));
                return;
            }
            try {
                LocalDate.parse(text.substring(6, 14), DateTimeFormatter.BASIC_ISO_DATE);
            } catch (java.time.DateTimeException invalid) {
                output.setText(panel.t("出生日期无效"));
                return;
            }
            int sum = 0;
            for (int i = 0; i < weights.length; i += 1) sum += (text.charAt(i) - '0') * weights[i];
            output.setText(panel.t("10X98765432".charAt(sum % 11) == text.charAt(17) ? "校验通过" : "校验位不匹配"));
        });
        panel.add(output);
    }
}
