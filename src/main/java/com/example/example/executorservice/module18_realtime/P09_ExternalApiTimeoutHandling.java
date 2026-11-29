package com.example.example.executorservice.module18_realtime;

import java.util.concurrent.*;

/**
 * Topic: External Api Timeout Handling
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A request deadline bounds local waiting.
 *
 * Why do we need it?
 * Block an external call.
 *
 * How does it work internally?
 * Cancel outstanding work and configure real client I/O deadlines too.
 *
 * Step-by-step execution:
 * 1. Block an external call.
 * 2. Expire the caller's wait.
 * 3. Cancel the outstanding request and release its gate.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> timed get -> slow external call
 *                | deadline
 *                +-> cancel outstanding call
 * }</pre>
 *
 * Real-world use case: Process service requests with explicit resource limits.
 *
 * Advantages: A deadline lets the caller recover from missing or slow results.
 *
 * Disadvantages: A waiting deadline alone may leave work consuming capacity.
 *
 * Common mistakes: Restarting a full timeout budget at every downstream step.
 *
 * A waiting deadline can expire before the external call finishes. Propagate cancellation where
 * the client supports it. Bound the outstanding call count even when the caller has already
 * returned.
 *
 * Interview questions: Where should an external call deadline be enforced?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] deadline expired
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P09_ExternalApiTimeoutHandling {
    public static void main(String[] args) throws Exception {
        // Block an external call.
        try (var pool = Executors.newFixedThreadPool(2)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            var task = pool.submit(() -> { await(release); return "ready"; });
            try { log(task.get(25, TimeUnit.MILLISECONDS)); }
            catch (TimeoutException expired) { log("deadline expired"); }
            finally { task.cancel(true); release.countDown(); }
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
