package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Complete On Timeout
 *
 * Difficulty: Advanced
 *
 * What is it?
 * completeOnTimeout supplies a normal fallback when the deadline wins.
 *
 * Why do we need it?
 * Bound the response time of a lookup.
 *
 * How does it work internally?
 * The supplier may still be running.
 *
 * Step-by-step execution:
 * 1. Gate a slow supplier.
 * 2. Install a normal timeout fallback.
 * 3. Read it before releasing the supplier.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> source stage -> continuation -> outcome
 * }</pre>
 *
 * Real-world use case: Compose independent service responses.
 *
 * Advantages: A deadline lets the caller recover from missing or slow results.
 *
 * Disadvantages: A waiting deadline alone may leave work consuming capacity.
 *
 * Common mistakes: Restarting a full timeout budget at every downstream step.
 *
 * Interview questions: What controls complete on timeout in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] cached
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P17_CompleteOnTimeoutExample {
    public static void main(String[] args) throws Exception {
        // Gate a slow supplier.
        try (var pool = Executors.newFixedThreadPool(2)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            var work = CompletableFuture.supplyAsync(() -> { await(release); return "live"; }, pool);
            try { log(work.completeOnTimeout("cached", 20, TimeUnit.MILLISECONDS).join()); }
            finally { release.countDown(); }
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
