package com.example.example.executorservice.module20_interview;

import java.util.concurrent.*;

/**
 * Topic: Execute Task With Timeout
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A timed get bounds waiting for one result and leaves cancellation to the owner.
 *
 * Why do we need it?
 * Limit how long a caller waits for a task.
 *
 * How does it work internally?
 * A timed get bounds waiting for one result and leaves cancellation to the owner.
 *
 * Step-by-step execution:
 * 1. Set a timeout on a gated computation.
 * 2. Handle the timeout.
 * 3. Release and collect its actual result.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: a request-wide deadline shared across all waits.
 *
 * Advantages: A deadline lets the caller recover from missing or slow results.
 *
 * Disadvantages: A waiting deadline alone may leave work consuming capacity.
 *
 * Common mistakes: Restarting a full timeout budget at every downstream step.
 *
 * Interview questions: Limit how long a caller waits for a task. Follow-up: Who should cancel the
 * underlying operation?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] deadline expired
 * [main] ready
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P10_ExecuteTaskWithTimeout {
    public static void main(String[] args) throws Exception {
        // Set a timeout on a gated computation.
        try (var pool = Executors.newFixedThreadPool(2)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            var task = pool.submit(() -> { await(release); return "ready"; });
            try { log(task.get(25, TimeUnit.MILLISECONDS)); }
            catch (TimeoutException expired) { log("deadline expired"); }
            finally { release.countDown(); }
            log(task.get());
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
