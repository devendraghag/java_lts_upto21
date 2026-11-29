package com.example.example.executorservice.module03_threadpools;

import java.util.concurrent.*;

/**
 * Topic: Schedule At Fixed Rate
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Fixed rate calculates targets from the original start time.
 *
 * Why do we need it?
 * Run periodic checks or a one-time reminder.
 *
 * How does it work internally?
 * Late executions can follow immediately. A scheduled pool creates reusable platform workers up to
 * its core target as work arrives. Busy workers leave tasks in an unbounded delay-ordered queue.
 * Core workers normally remain idle between jobs. New submissions after shutdown are rejected by
 * default.
 *
 * Step-by-step execution:
 * 1. Start a periodic series.
 * 2. Observe three ticks.
 * 3. Cancel the series.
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
 * Interview questions: What controls schedule at fixed rate in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] tick ns=95636893782400
 * [pool-1-thread-1] tick ns=95636918651600
 * [pool-1-thread-1] tick ns=95636918793700
 * [pool-1-thread-1] tick ns=95636918872600
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P11_ScheduleAtFixedRate {
    public static void main(String[] args) throws Exception {
        // Start a periodic series.
        try (var pool = Executors.newScheduledThreadPool(2)) {
            var ticks = new CountDownLatch(3);
            var series = pool.scheduleAtFixedRate(() -> {
                log("tick ns=" + System.nanoTime());
                ticks.countDown();
            }, 0, 10, TimeUnit.MILLISECONDS);
            try {
                await(ticks);
            } finally {
                // Stop future ticks and allow a tick already in progress to finish.
                series.cancel(false);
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

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
