package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Completable Future Timeout
 *
 * Difficulty: Advanced
 *
 * What is it?
 * orTimeout completes the same stage exceptionally.
 *
 * Why do we need it?
 * Bound the response time of a lookup.
 *
 * How does it work internally?
 * Timeout and CompletableFuture.cancel do not interrupt the underlying supplier.
 *
 * Step-by-step execution:
 * 1. Hold a supplier behind a gate.
 * 2. Expire the stage deadline.
 * 3. Release the still-owned underlying work.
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
 * Interview questions: Does orTimeout interrupt the supplier?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] java.util.concurrent.TimeoutException
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P16_CompletableFutureTimeout {
    public static void main(String[] args) throws Exception {
        // Hold a supplier behind a gate.
        try (var pool = Executors.newFixedThreadPool(2)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            var work = CompletableFuture.supplyAsync(() -> { await(release); return "live"; }, pool);
            try { work.orTimeout(20, TimeUnit.MILLISECONDS).join(); }
            catch (CompletionException expired) { log(expired.getCause()); }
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
