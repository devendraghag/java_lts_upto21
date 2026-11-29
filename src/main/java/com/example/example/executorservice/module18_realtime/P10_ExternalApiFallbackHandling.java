package com.example.example.executorservice.module18_realtime;

import java.util.concurrent.*;

/**
 * Topic: External Api Fallback Handling
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Map an expected downstream failure to a visibly degraded response.
 *
 * Why do we need it?
 * Simulate a pricing failure.
 *
 * How does it work internally?
 * Cached data may be stale.
 *
 * Step-by-step execution:
 * 1. Simulate a pricing failure.
 * 2. Map it to a cached response.
 * 3. Expose the fallback in the result.
 *
 * Architecture diagram:
 * <pre>{@code
 * Pricing request -> live lookup -> failure -> cached price
 * }</pre>
 *
 * Real-world use case: Process service requests with explicit resource limits.
 *
 * Advantages: Independent operations can overlap.
 *
 * Disadvantages: In-process tasks depend on application lifetime.
 *
 * Common mistakes: Creating a platform pool for every request.
 *
 * The cached price is a visible partial recovery. Bound live-call latency, track cache age and
 * avoid serving cached values where freshness is mandatory.
 *
 * Interview questions: What controls external api fallback handling in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] cached price: 25 USD
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P10_ExternalApiFallbackHandling {
    public static void main(String[] args) throws Exception {
        // Simulate a pricing failure.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var live = CompletableFuture.<String>supplyAsync(() -> { throw new IllegalStateException("pricing unavailable"); }, pool);
            log(live.exceptionally(failure -> "cached price: 25 USD").join());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
