package com.example.example.executorservice.module12_scheduling;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.*;

/**
 * Topic: Scheduled Report Generation
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A periodic job produces numbered reports.
 *
 * Why do we need it?
 * Withdraw jobs whose results are no longer needed.
 *
 * How does it work internally?
 * In production use a durable record to track required reports.
 *
 * Step-by-step execution:
 * 1. Increment the report sequence.
 * 2. Log generated reports.
 * 3. Cancel the scheduled series.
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
 * Interview questions: What controls scheduled report generation in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] generated report 1
 * [pool-1-thread-1] generated report 2
 * [pool-1-thread-1] generated report 3
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P12_ScheduledReportGeneration {
    public static void main(String[] args) throws Exception {
        // Increment the report sequence.
        try (var pool = Executors.newScheduledThreadPool(2)) {
            var report = new AtomicInteger();
            var ticks = new CountDownLatch(3);
            var series = pool.scheduleWithFixedDelay(() -> {
                log("generated report " + report.incrementAndGet());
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
