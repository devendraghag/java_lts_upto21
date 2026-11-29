package com.example.example.executorservice.module12_scheduling;

import java.util.concurrent.*;

/**
 * Topic: Fixed Rate Scheduling
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Fixed rate preserves the sequence of target start times.
 *
 * Why do we need it?
 * Withdraw jobs whose results are no longer needed.
 *
 * How does it work internally?
 * Fixed rate preserves the sequence of target start times.
 *
 * Step-by-step execution:
 * 1. Schedule against a fixed starting cadence.
 * 2. Record tick times.
 * 3. Stop after the latch opens.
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
 * Interview questions: What is the time reference for fixed rate?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] rate ns=95653429799200
 * [pool-1-thread-1] rate ns=95653455993700
 * [pool-1-thread-1] rate ns=95653456211400
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P04_FixedRateScheduling {
    public static void main(String[] args) throws Exception {
        // Schedule against a fixed starting cadence.
        try (var pool = Executors.newScheduledThreadPool(2)) {
            var ticks = new CountDownLatch(3);
            var series = pool.scheduleAtFixedRate(() -> {
                log("rate" + " ns=" + System.nanoTime());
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
