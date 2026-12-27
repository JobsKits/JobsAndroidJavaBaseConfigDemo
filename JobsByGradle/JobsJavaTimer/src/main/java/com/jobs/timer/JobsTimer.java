package com.jobs.timer;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.util.function.LongSupplier;

/** 时长单位为毫秒。调度和取消在主线程执行，页面销毁时取消持有的任务。 */
public final class JobsTimer {
    private JobsTimer() { }

    public interface Task {
        void cancel();
    }

    interface Queue {
        Task post(long delay, Runnable action);
    }

    private static Queue mainQueue() {
        Handler handler = new Handler(Looper.getMainLooper());
        return (delay, action) -> {
            handler.postDelayed(action, delay);
            return () -> handler.removeCallbacks(action);
        };
    }

    private static long positive(long value) {
        if (value <= 0) throw new IllegalArgumentException("Duration must be positive");
        return value;
    }

    public static final class Stopwatch {
        private final LongSupplier now;
        private long accumulated;
        private long started = -1;

        public Stopwatch() {
            this(SystemClock::elapsedRealtime);
        }

        Stopwatch(LongSupplier now) {
            this.now = now;
        }

        public boolean running() {
            return started >= 0;
        }

        public long elapsed() {
            return running() ? accumulated + (now.getAsLong() - started) : accumulated;
        }

        public void start() {
            if (!running()) started = now.getAsLong();
        }

        public void pause() {
            accumulated = elapsed();
            started = -1;
        }

        public void reset() {
            accumulated = 0;
            started = -1;
        }
    }

    public static final class Countdown {
        private final Stopwatch watch;
        private long duration;

        public Countdown(long durationMs) {
            this(durationMs, SystemClock::elapsedRealtime);
        }

        Countdown(long durationMs, LongSupplier now) {
            duration = positive(durationMs);
            watch = new Stopwatch(now);
        }

        public long duration() {
            return duration;
        }

        public long remaining() {
            return Math.max(0, duration - watch.elapsed());
        }

        public boolean running() {
            return watch.running() && remaining() > 0;
        }

        public void start() {
            if (remaining() > 0) watch.start();
        }

        public void pause() {
            watch.pause();
        }

        public void reset() {
            watch.reset();
        }

        public void reset(long durationMs) {
            duration = positive(durationMs);
            reset();
        }
    }

    public static final class Throttle {
        private final long window;
        private final LongSupplier now;
        private long last = -1;

        public Throttle(long windowMs) {
            this(windowMs, SystemClock::elapsedRealtime);
        }

        Throttle(long windowMs, LongSupplier now) {
            window = positive(windowMs);
            this.now = now;
        }

        public boolean allow() {
            long current = now.getAsLong();
            if (last >= 0 && current - last < window) return false;
            last = current;
            return true;
        }
    }

    public static final class Debouncer implements Task {
        private final long delay;
        private final Queue queue;
        private Task pending;

        public Debouncer(long delayMs) {
            this(delayMs, mainQueue());
        }

        Debouncer(long delayMs, Queue queue) {
            delay = positive(delayMs);
            this.queue = queue;
        }

        public void submit(Runnable action) {
            cancel();
            pending = queue.post(delay, () -> {
                pending = null;
                action.run();
            });
        }

        @Override public void cancel() {
            if (pending != null) pending.cancel();
            pending = null;
        }
    }

    /** immediate 为 true 时立即调用一次，否则在主线程下一次调度时开始。 */
    public static Task tick(long periodMs, boolean immediate, Runnable action) {
        return tick(periodMs, immediate, action, mainQueue());
    }

    static Task tick(long periodMs, boolean immediate, Runnable action, Queue queue) {
        positive(periodMs);
        class Ticker implements Runnable, Task {
            private boolean cancelled;
            private Task pending;

            @Override public void run() {
                if (cancelled) return;
                action.run();
                if (!cancelled) pending = queue.post(periodMs, this);
            }

            @Override public void cancel() {
                cancelled = true;
                if (pending != null) pending.cancel();
                pending = null;
            }
        }
        Ticker ticker = new Ticker();
        if (immediate) ticker.run();
        else ticker.pending = queue.post(0, ticker);
        return ticker;
    }
}
