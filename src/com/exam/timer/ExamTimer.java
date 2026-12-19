package com.exam.timer;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe countdown timer using ScheduledExecutorService.
 * Automatically notifies when time runs out to support auto-submission.
 */
public class ExamTimer {
    private final int totalDurationSeconds;
    private final AtomicInteger remainingSeconds;
    private final AtomicBoolean timeUp = new AtomicBoolean(false);
    private final ScheduledExecutorService scheduler;
    private ScheduledFuture<?> scheduledTask;
    private long startTimeMillis;
    private Runnable onTimeUpCallback;

    public ExamTimer(int durationSeconds) {
        this.totalDurationSeconds = Math.max(durationSeconds, 5);
        this.remainingSeconds = new AtomicInteger(this.totalDurationSeconds);
        // Daemon thread pool so it won't block JVM shutdown if needed
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "Exam-Timer-Thread");
            t.setDaemon(true);
            return t;
        });
    }

    public void setOnTimeUpCallback(Runnable callback) {
        this.onTimeUpCallback = callback;
    }

    public void start() {
        this.startTimeMillis = System.currentTimeMillis();
        this.scheduledTask = scheduler.scheduleAtFixedRate(() -> {
            int current = remainingSeconds.decrementAndGet();
            if (current <= 0) {
                timeUp.set(true);
                if (scheduledTask != null) {
                    scheduledTask.cancel(false);
                }
                if (onTimeUpCallback != null) {
                    try {
                        onTimeUpCallback.run();
                    } catch (Exception ignored) {
                    }
                }
            }
        }, 1, 1, TimeUnit.SECONDS);
    }

    public boolean isTimeUp() {
        return timeUp.get() || remainingSeconds.get() <= 0;
    }

    public int getRemainingSeconds() {
        return Math.max(0, remainingSeconds.get());
    }

    public int getTotalDurationSeconds() {
        return totalDurationSeconds;
    }

    public long getElapsedTimeSeconds() {
        if (startTimeMillis == 0) return 0;
        long elapsed = (System.currentTimeMillis() - startTimeMillis) / 1000;
        return Math.min(elapsed, totalDurationSeconds);
    }

    public String getFormattedTimeRemaining() {
        int rem = getRemainingSeconds();
        int minutes = rem / 60;
        int seconds = rem % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public void stop() {
        if (scheduledTask != null) {
            scheduledTask.cancel(true);
        }
        scheduler.shutdownNow();
    }
}
