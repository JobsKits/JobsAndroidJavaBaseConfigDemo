package com.jobs.timer;

import org.junit.Test;

import java.util.ArrayDeque;

import static org.junit.Assert.*;

public class JobsTimerTest {
    private long now;
    private final ArrayDeque<Runnable> tasks = new ArrayDeque<>();
    private final JobsTimer.Queue queue = (delay, action) -> {
        tasks.add(action);
        return () -> tasks.remove(action);
    };

    @Test public void stopwatchExcludesPausedTimeAndIgnoresRepeatedStart() {
        JobsTimer.Stopwatch watch = new JobsTimer.Stopwatch(() -> now);
        watch.start();
        now = 50;
        watch.start();
        now = 100;
        watch.pause();
        now = 200;
        assertEquals(100, watch.elapsed());
        watch.start();
        now = 350;
        assertEquals(250, watch.elapsed());
        watch.reset();
        assertEquals(0, watch.elapsed());
        assertFalse(watch.running());
    }

    @Test public void countdownResumesClampsAndResets() {
        JobsTimer.Countdown timer = new JobsTimer.Countdown(7000, () -> now);
        timer.start();
        now = 2500;
        timer.pause();
        now = 8500;
        assertEquals(4500, timer.remaining());
        timer.start();
        now = 14000;
        assertEquals(0, timer.remaining());
        assertFalse(timer.running());
        timer.reset(10000);
        assertEquals(10000, timer.remaining());
        assertFalse(timer.running());
    }

    @Test public void throttleAcceptsBoundary() {
        JobsTimer.Throttle throttle = new JobsTimer.Throttle(800, () -> now);
        assertTrue(throttle.allow());
        now = 799;
        assertFalse(throttle.allow());
        now = 800;
        assertTrue(throttle.allow());
    }

    @Test public void debounceReplacesPendingActionAndCancels() {
        JobsTimer.Debouncer debounce = new JobsTimer.Debouncer(600, queue);
        debounce.submit(() -> fail("Superseded action ran"));
        debounce.submit(() -> now++);
        assertEquals(1, tasks.size());
        tasks.remove().run();
        assertEquals(1, now);
        debounce.submit(() -> fail("Cancelled action ran"));
        debounce.cancel();
        assertTrue(tasks.isEmpty());
    }

    @Test public void tickCanBeCancelledFromItsOwnCallback() {
        JobsTimer.Task[] handle = new JobsTimer.Task[1];
        handle[0] = JobsTimer.tick(100, true, () -> {
            if (++now == 2) handle[0].cancel();
        }, queue);
        assertEquals(1, now);
        tasks.remove().run();
        assertEquals(2, now);
        assertTrue(tasks.isEmpty());
        JobsTimer.Task deferred = JobsTimer.tick(100, false, () -> fail("Cancelled tick ran"), queue);
        deferred.cancel();
        assertTrue(tasks.isEmpty());
    }

    @Test public void rejectsInvalidDuration() {
        assertThrows(IllegalArgumentException.class, () -> new JobsTimer.Countdown(0, () -> now));
        assertThrows(IllegalArgumentException.class, () -> JobsTimer.tick(-1, true, () -> {}, queue));
    }
}
