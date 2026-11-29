package com.example.example.executorservice.module03_threadpools;

import java.util.concurrent.*;

/**
 * Topic: Fixed Rate Vs Fixed Delay
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Both series simulate 20 ms of work with a 10 ms interval.
 *
 * Why do we need it?
 * Run periodic checks or a one-time reminder.
 *
 * How does it work internally?
 * Compare spacing between completion timestamps. A scheduled pool creates reusable platform
 * workers up to its core target as work arrives. Busy workers leave tasks in an unbounded
 * delay-ordered queue. Core workers normally remain idle between jobs. New submissions after
 * shutdown are rejected by default.
 *
 * Step-by-step execution:
 * 1. Run long tasks at fixed rate.
 * 2. Repeat with fixed delay.
 * 3. Compare successive timestamps.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> pool policy -> workers -> tasks
 * }</pre>
 *
 * Real-world use case: Choose execution capacity for a service.
 *
 * Advantages: A worker sleeps until eligible work exists.
 *
 * Disadvantages: Long jobs delay other eligible tasks, especially with a single scheduler worker.
 *
 * Common mistakes: Assuming cancellation always removes the queue entry immediately.
 *
 * Interview questions: What controls fixed rate vs fixed delay in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] rate95637003232900
 * [pool-1-thread-1] rate95637065245100
 * [pool-1-thread-1] rate95637096582400
 * [pool-1-thread-1] rate95637127806900
 * [pool-1-thread-2] delay95637128118500
 * [pool-1-thread-1] delay95637173847700
 * [pool-1-thread-1] delay95637220954400
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P13_FixedRateVsFixedDelay {
    public static void main(String[] args) throws Exception {
        // Run long tasks at fixed rate.
        try (var pool = Executors.newScheduledThreadPool(2)) {
            {
                var ticks = new CountDownLatch(3);
                var series = pool.scheduleAtFixedRate(() -> {
                    log(io("rate") + System.nanoTime());
                    ticks.countDown();
                }, 0, 10, TimeUnit.MILLISECONDS);
                try {
                    await(ticks);
                } finally {
                    // Stop future ticks and allow a tick already in progress to finish.
                    series.cancel(false);
                }
            }
            {
                var ticks = new CountDownLatch(3);
                var series = pool.scheduleWithFixedDelay(() -> {
                    log(io("delay") + System.nanoTime());
                    ticks.countDown();
                }, 0, 10, TimeUnit.MILLISECONDS);
                try {
                    await(ticks);
                } finally {
                    series.cancel(false);
                }
            }
        }
    }

    private static void await(CountDownLatch gate) {
        try {
            if (!gate.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Gate timed out");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    // Stand-in for a blocking downstream call. No network access is needed.
    private static String io(String result) {
        try {
            Thread.sleep(20);
            return result;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new CancellationException("Call interrupted");
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
