package com.example.example.executorservice.module12_scheduling;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.*;

/**
 * Topic: Health Check Scheduler
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Fixed delay prevents a slow health check from triggering a burst of catch-up probes.
 *
 * Why do we need it?
 * Withdraw jobs whose results are no longer needed.
 *
 * How does it work internally?
 * Fixed delay prevents a slow health check from triggering a burst of catch-up probes.
 *
 * Step-by-step execution:
 * 1. Perform a simulated health probe.
 * 2. Number the result.
 * 3. Stop after observing three probes.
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
 * Interview questions: What controls health check scheduler in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] health probe 1: UP
 * [pool-1-thread-1] health probe 2: UP
 * [pool-1-thread-1] health probe 3: UP
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P10_HealthCheckScheduler {
    public static void main(String[] args) throws Exception {
        // Perform a simulated health probe.
        try (var pool = Executors.newScheduledThreadPool(2)) {
            var probes = new AtomicInteger();
            var ticks = new CountDownLatch(3);
            var series = pool.scheduleWithFixedDelay(() -> {
                log("health probe " + probes.incrementAndGet() + ": " + io("UP"));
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
