package com.example.example.executorservice.module18_realtime;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Product Inventory Pricing Aggregation
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Fan out product, inventory and price lookups, then assemble their values in a stable response
 * order.
 *
 * Why do we need it?
 * Submit product, inventory and price.
 *
 * How does it work internally?
 * Fan out product, inventory and price lookups, then assemble their values in a stable response
 * order.
 *
 * Step-by-step execution:
 * 1. Submit product, inventory and price.
 * 2. Wait on the typed handles.
 * 3. Assemble the fields in response order.
 *
 * Architecture diagram:
 * <pre>{@code
 * Product API -> three workers -> product / inventory / price -> product view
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
 * Inventory and price can start before product returns when the product ID is already known.
 * Use one response deadline. Missing price can be optional, while missing identity may make the
 * whole response unusable.
 *
 * Interview questions: How can an API reduce latency when assembling product details?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] [book, in stock, 25 USD]
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P02_ProductInventoryPricingAggregation {
    public static void main(String[] args) throws Exception {
        // Submit product, inventory and price.
        try (var pool = Executors.newFixedThreadPool(3)) {
            var product = pool.submit(() -> io("book"));
            var inventory = pool.submit(() -> io("in stock"));
            var pricing = pool.submit(() -> io("25 USD"));
            log(List.of(product.get(), inventory.get(), pricing.get()));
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
