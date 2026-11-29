package com.example.example.executorservice.module12_scheduling;

import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.*;

/**
 * Topic: Cache Refresh Scheduler
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A scheduler refreshes a cached value.
 *
 * Why do we need it?
 * Withdraw jobs whose results are no longer needed.
 *
 * How does it work internally?
 * AtomicReference publishes the new snapshot to readers.
 *
 * Step-by-step execution:
 * 1. Refresh a shared atomic cache.
 * 2. Read the published value.
 * 3. Cancel after a bounded run.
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
 * Interview questions: What controls cache refresh scheduler in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] cached=fresh
 * [pool-1-thread-1] cached=fresh
 * [pool-1-thread-1] cached=fresh
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P11_CacheRefreshScheduler {
    public static void main(String[] args) throws Exception {
        // Refresh a shared atomic cache.
        try (var pool = Executors.newScheduledThreadPool(2)) {
            var cache = new AtomicReference<>("old");
            var ticks = new CountDownLatch(3);
            var series = pool.scheduleWithFixedDelay(() -> {
                cache.set(io("fresh")); log("cached=" + cache.get());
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
