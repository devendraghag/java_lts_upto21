package com.example.example.executorservice.module12_scheduling;

import java.util.concurrent.*;

/**
 * Topic: Scheduled Task Cancellation
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Cancelling the handle prevents later invocations.
 *
 * Why do we need it?
 * Withdraw jobs whose results are no longer needed.
 *
 * How does it work internally?
 * cancel(false) permits a running invocation to finish.
 *
 * Step-by-step execution:
 * 1. Start a series.
 * 2. Observe the required ticks.
 * 3. Cancel without interrupting a running tick.
 *
 * Architecture diagram:
 * <pre>{@code
 * Clock -> eligible task -> scheduler worker
 * }</pre>
 *
 * Real-world use case: Schedule a periodic maintenance job.
 *
 * Advantages: Queued FutureTasks can skip their callable bodies.
 *
 * Disadvantages: A task already executing may continue if no interrupt is requested.
 *
 * Common mistakes: Assuming cancellation always removes the queue entry immediately.
 *
 * Interview questions: What controls scheduled task cancellation in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] active ns=95653890729100
 * [pool-1-thread-1] active ns=95653925588300
 * [pool-1-thread-1] active ns=95653941267400
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P07_ScheduledTaskCancellation {
    public static void main(String[] args) throws Exception {
        // Start a series.
        try (var pool = Executors.newScheduledThreadPool(2)) {
            var ticks = new CountDownLatch(3);
            var series = pool.scheduleWithFixedDelay(() -> {
                log("active" + " ns=" + System.nanoTime());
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
