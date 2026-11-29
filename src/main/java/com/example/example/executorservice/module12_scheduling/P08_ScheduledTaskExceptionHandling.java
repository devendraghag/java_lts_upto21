package com.example.example.executorservice.module12_scheduling;

import java.util.concurrent.*;

/**
 * Topic: Scheduled Task Exception Handling
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * An exception escaping one periodic invocation completes the series exceptionally and suppresses
 * future runs.
 *
 * Why do we need it?
 * Run periodic maintenance with a bounded observation window.
 *
 * How does it work internally?
 * An exception escaping one periodic invocation completes the series exceptionally and suppresses
 * future runs.
 *
 * Step-by-step execution:
 * 1. Throw from a periodic action.
 * 2. Inspect the series handle.
 * 3. Read the failure that ended repetition.
 *
 * Architecture diagram:
 * <pre>{@code
 * Clock -> eligible task -> scheduler worker
 * }</pre>
 *
 * Real-world use case: Schedule a periodic maintenance job.
 *
 * Advantages: The scheduler manages eligibility and prevents one series overlapping itself.
 *
 * Disadvantages: A slow job can miss its target and an escaping error ends the series.
 *
 * Common mistakes: Assuming wall-clock start times are guaranteed.
 *
 * Interview questions: Why did a periodic health check stop after one failure?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] java.lang.IllegalStateException: check failed
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P08_ScheduledTaskExceptionHandling {
    public static void main(String[] args) throws Exception {
        // Throw from a periodic action.
        try (var pool = Executors.newScheduledThreadPool(2)) {
            var series = pool.scheduleAtFixedRate(() -> { throw new IllegalStateException("check failed"); },
                    0, 10, TimeUnit.MILLISECONDS);
            try { series.get(); } catch (ExecutionException stopped) { log(stopped.getCause()); }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
