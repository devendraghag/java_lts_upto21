package com.example.example.executorservice.module18_realtime;

import java.util.concurrent.*;

/**
 * Topic: Complete Product Aggregation Workflow
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Start three lookups concurrently.
 *
 * Why do we need it?
 * Start three independent lookups.
 *
 * How does it work internally?
 * Price has a local fallback and the full response has an overall deadline.
 *
 * Step-by-step execution:
 * 1. Start three independent lookups.
 * 2. Recover the optional price.
 * 3. Combine stock and product under one overall deadline.
 *
 * Architecture diagram:
 * <pre>{@code
 * Product API -> concurrent product + stock + price
 *                                       price failure -> cached price
 *                       successful fields + fallback -> response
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
 * Product and stock are required; price has a cached fallback. The combined deadline bounds
 * caller latency. Failing a stage does not automatically cancel sibling work or free downstream
 * resources.
 *
 * Interview questions: What controls complete product aggregation workflow in this program? Which
 * part would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] book, in stock, cached 25 USD
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P21_CompleteProductAggregationWorkflow {
    public static void main(String[] args) throws Exception {
        // Start three independent lookups.
        try (var pool = Executors.newFixedThreadPool(3)) {
            var product = CompletableFuture.supplyAsync(() -> io("book"), pool);
            var stock = CompletableFuture.supplyAsync(() -> io("in stock"), pool);
            var price = CompletableFuture.<String>supplyAsync(() -> { throw new IllegalStateException("offline"); }, pool)
                    .orTimeout(100, TimeUnit.MILLISECONDS).exceptionally(error -> "cached 25 USD");
            var response = product.thenCombine(stock, (p, s) -> p + ", " + s)
                    .thenCombine(price, (summary, p) -> summary + ", " + p);
            log(response.orTimeout(2, TimeUnit.SECONDS).join());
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
