package com.jobs.androidjava.demos;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class TimerLabs {
    static final String[] IDS = {
            "TimerDemoVC", "JobsTimerMgrDemoVC", "JobsWorkerDemoVC", "JobsCountdownDemoVC",
            "JobsCountdownLayerDemoVC", "ClockDemoVC", "JobsSysProgressDemoVC", "JobsProgressDemoVC",
            "FTDashboadDemoVC", "JobsImageRotationDemoVC", "AnimatedButtonNumberDemoVC",
            "AnimationEffectLabelDemoVC", "JobsMarqueeDemoVC"
    };

    static void render(DemoPanel panel, String id) {
        switch (id) {
            case "JobsCountdownDemoVC", "JobsCountdownLayerDemoVC" -> countdown(panel, id.endsWith("LayerDemoVC"), 7);
            case "JobsSysProgressDemoVC", "JobsProgressDemoVC", "FTDashboadDemoVC" -> progress(panel, id);
            case "ClockDemoVC" -> clock(panel);
            case "JobsWorkerDemoVC" -> worker(panel);
            case "JobsImageRotationDemoVC" -> rotation(panel);
            case "AnimatedButtonNumberDemoVC", "AnimationEffectLabelDemoVC" -> animatedNumber(panel, id.equals("AnimatedButtonNumberDemoVC"));
            case "JobsMarqueeDemoVC" -> marquee(panel);
            default -> stopwatch(panel, true);
        }
    }

    private static final class Stopwatch {
        long accumulated;
        long started = -1;

        boolean running() { return started >= 0; }

        long elapsed() {
            return running() ? accumulated + SystemClock.elapsedRealtime() - started : accumulated;
        }

        void start() {
            if (!running()) started = SystemClock.elapsedRealtime();
        }

        void pause() {
            accumulated = elapsed();
            started = -1;
        }

        void reset() {
            accumulated = 0;
            started = -1;
        }
    }

    private static void stopwatch(DemoPanel panel, boolean splits) {
        Stopwatch watch = new Stopwatch();
        panel.add(panel.caption(splits ? "多段秒表 · 各分段取自单调时钟，暂停后可继续累计。" : "使用单调时钟记录历时，暂停和恢复不会产生累计误差。"));
        TextView elapsed = meter(panel, "00:00.00");
        TextView status = panel.caption("计时已停止");
        panel.add(status);
        tick(panel, 40, () -> elapsed.setText(duration(watch.elapsed())));
        panel.action("开始计时", () -> {
            watch.start();
            status.setText(panel.t("计时中"));
        });
        panel.action("暂停计时", () -> {
            watch.pause();
            elapsed.setText(duration(watch.elapsed()));
            status.setText(panel.t("已暂停"));
        });
        List<String> laps = new ArrayList<>();
        TextView lapOutput = panel.text("");
        if (splits) panel.action("记录分段", () -> {
            if (!watch.running()) return;
            laps.add(laps.size() + ". " + duration(watch.elapsed()));
            lapOutput.setText(String.join("\n", laps));
        });
        panel.action("归零", () -> {
            watch.reset();
            laps.clear();
            lapOutput.setText("");
            elapsed.setText(duration(0));
            status.setText(panel.t("计时已停止"));
        });
        if (splits) panel.add(lapOutput);
    }

    private static String duration(long milliseconds) {
        return String.format(Locale.ROOT, "%02d:%02d.%02d", milliseconds / 60_000,
                milliseconds / 1000 % 60, milliseconds / 10 % 100);
    }

    private static void countdown(DemoPanel panel, boolean layer, int initial) {
        EditText seconds = panel.field("倒计时（秒）", Integer.toString(initial));
        seconds.setInputType(InputType.TYPE_CLASS_NUMBER);
        panel.add(seconds);
        TextView remaining = meter(panel, initial + " s");
        TextView status = panel.caption("就绪");
        panel.add(status);
        ProgressBar progress = horizontalProgress(panel);
        if (layer) panel.add(progress);
        Stopwatch watch = new Stopwatch();
        int[] duration = {initial};
        Runnable update = () -> {
            long left = Math.max(0, duration[0] * 1000L - watch.elapsed());
            remaining.setText(((left + 999) / 1000) + " s");
            if (layer) progress.setProgress((int) (100 - left * 100 / (duration[0] * 1000L)));
            if (left == 0 && watch.running()) {
                watch.pause();
                status.setText(panel.t("倒计时结束"));
            }
        };
        tick(panel, 100, update);
        panel.action("开始倒计时", () -> {
            try {
                int value = Integer.parseInt(seconds.getText().toString().trim());
                if (value < 1 || value > 3600) throw new NumberFormatException();
                duration[0] = value;
                watch.reset();
                watch.start();
                status.setText(panel.t("倒计时中"));
                update.run();
            } catch (NumberFormatException badInput) {
                seconds.setError(panel.t("请输入 1–3600 秒。"));
            }
        });
        panel.action("暂停倒计时", () -> {
            if (watch.running()) {
                watch.pause();
                status.setText(panel.t("已暂停"));
            }
        });
        panel.action("继续计时", () -> {
            if (watch.elapsed() >= duration[0] * 1000L) return;
            watch.start();
            status.setText(panel.t("倒计时中"));
        });
        panel.action("重置", () -> {
            watch.reset();
            status.setText(panel.t("就绪"));
            update.run();
        });
    }

    private static void clock(DemoPanel panel) {
        TextView output = meter(panel, "");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.forLanguageTag(panel.locale));
        tick(panel, 250, () -> output.setText(LocalTime.now().format(formatter)));
        panel.add(panel.caption("系统本地时间"));
    }

    private static void progress(DemoPanel panel, String route) {
        TextView value = meter(panel, "0%");
        ProgressBar progress = horizontalProgress(panel);
        if ("FTDashboadDemoVC".equals(route)) {
            progress = new ProgressBar(panel.activity, null, android.R.attr.progressBarStyleHorizontal);
            progress.setMax(100);
            progress.setProgressTintList(ColorStateList.valueOf(panel.ui.accent));
            progress.setScaleY(2);
        }
        panel.add(progress);
        SeekBar slider = new SeekBar(panel.activity);
        slider.setMax(100);
        slider.setProgressTintList(ColorStateList.valueOf(panel.ui.accent));
        slider.setThumbTintList(ColorStateList.valueOf(panel.ui.accent));
        slider.setContentDescription(panel.t("拖动调整进度"));
        panel.add(slider);
        ProgressBar bar = progress;
        Stopwatch watch = new Stopwatch();
        Runnable reset = () -> {
            watch.reset();
            slider.setProgress(0);
        };
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int percent, boolean userChange) {
                if (userChange) watch.reset();
                bar.setProgress(percent);
                value.setText(percent + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        panel.action("播放进度动画", () -> {
            reset.run();
            watch.start();
        });
        panel.action("归零", reset);
        tick(panel, 32, () -> {
            if (!watch.running()) return;
            int percent = (int) Math.min(100, watch.elapsed() / 24);
            slider.setProgress(percent);
            if (percent == 100) watch.pause();
        });
    }

    private static void worker(DemoPanel panel) {
        TextView status = meter(panel, "0 / 5");
        TextView text = panel.caption("等待启动");
        panel.add(text);
        Handler handler = new Handler(Looper.getMainLooper());
        int[] step = {0};
        Runnable task = new Runnable() {
            @Override public void run() {
                step[0] += 1;
                status.setText(step[0] + " / 5");
                if (step[0] < 5) handler.postDelayed(this, 450);
                else text.setText(panel.t("分步任务全部完成"));
            }
        };
        panel.action("启动分步任务", () -> {
            handler.removeCallbacks(task);
            step[0] = 0;
            status.setText("0 / 5");
            text.setText(panel.t("工作中"));
            handler.postDelayed(task, 450);
        });
        panel.action("取消", () -> {
            handler.removeCallbacks(task);
            text.setText(panel.t("任务已取消"));
        });
        panel.cleanup(() -> handler.removeCallbacks(task));
    }

    private static void rotation(DemoPanel panel) {
        ImageView compass = new ImageView(panel.activity);
        compass.setImageResource(android.R.drawable.ic_menu_compass);
        compass.setColorFilter(panel.ui.accent);
        compass.setContentDescription(panel.t("旋转图像"));
        android.widget.LinearLayout.LayoutParams image = new android.widget.LinearLayout.LayoutParams(panel.ui.dp(104), panel.ui.dp(104));
        image.gravity = Gravity.CENTER;
        panel.root.addView(compass, image);
        TextView output = panel.caption("就绪");
        ObjectAnimator animation = ObjectAnimator.ofFloat(compass, "rotation", 0, 360);
        animation.setDuration(1600);
        animation.setRepeatCount(ValueAnimator.INFINITE);
        panel.action("开始旋转", () -> {
            if (animation.isPaused()) animation.resume();
            else if (!animation.isStarted()) animation.start();
            output.setText(panel.t("旋转中"));
        });
        panel.action("暂停旋转", () -> {
            if (animation.isStarted()) animation.pause();
            output.setText(panel.t("已暂停"));
        });
        panel.action("重置", () -> {
            animation.cancel();
            compass.setRotation(0);
            output.setText(panel.t("就绪"));
        });
        panel.add(output);
        panel.cleanup(animation::cancel);
    }

    private static void animatedNumber(DemoPanel panel, boolean button) {
        TextView display = button ? panel.action("0", () -> {}) : meter(panel, "0");
        int[] amount = {0};
        ValueAnimator[] animation = {null};
        Runnable advance = () -> {
            if (animation[0] != null) animation[0].cancel();
            ValueAnimator tween = ValueAnimator.ofInt(amount[0], amount[0] + 120);
            tween.setDuration(700);
            tween.addUpdateListener(value -> {
                amount[0] = (Integer) value.getAnimatedValue();
                display.setText(Integer.toString(amount[0]));
            });
            animation[0] = tween;
            tween.start();
        };
        if (button) display.setOnClickListener(view -> advance.run());
        panel.action("播放数字动画", advance);
        panel.action("归零", () -> {
            if (animation[0] != null) animation[0].cancel();
            amount[0] = 0;
            display.setText("0");
        });
        panel.cleanup(() -> { if (animation[0] != null) animation[0].cancel(); });
    }

    private static void marquee(DemoPanel panel) {
        EditText words = panel.field("跑马灯文字", "Jobs · Android · 跑马灯本地演示 · Demo 功能列表 · Swift UIKit 同源目录");
        panel.add(words);
        TextView line = panel.ui.text(words.getText(), 20, panel.ui.text);
        panel.ui.pad(line, 12, 16);
        line.setSingleLine(true);
        line.setEllipsize(TextUtils.TruncateAt.MARQUEE);
        line.setMarqueeRepeatLimit(-1);
        line.setBackground(panel.ui.shape(panel.ui.surface, panel.ui.border, 11));
        panel.add(line);
        panel.action("开始滚动", () -> {
            line.setText(words.getText());
            line.setSelected(true);
        });
        panel.action("暂停滚动", () -> line.setSelected(false));
    }

    private static ProgressBar horizontalProgress(DemoPanel panel) {
        ProgressBar progress = new ProgressBar(panel.activity, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgressTintList(ColorStateList.valueOf(panel.ui.accent));
        return progress;
    }

    private static TextView meter(DemoPanel panel, String text) {
        TextView value = panel.ui.heading(text, 32);
        panel.ui.pad(value, 8, 16);
        value.setGravity(Gravity.CENTER);
        value.setBackground(panel.ui.shape(panel.ui.surface, panel.ui.border, 13));
        panel.add(value);
        return value;
    }

    private static void tick(DemoPanel panel, long period, Runnable update) {
        Handler handler = new Handler(Looper.getMainLooper());
        Runnable ticker = new Runnable() {
            @Override public void run() {
                if (!panel.active()) return;
                update.run();
                handler.postDelayed(this, period);
            }
        };
        ticker.run();
        panel.cleanup(() -> handler.removeCallbacks(ticker));
    }
}
