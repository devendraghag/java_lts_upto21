package com.example.example.executorservice.module18_realtime;

import java.util.concurrent.*;

/**
 * Topic: Parallel Product Service Calls
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Product and pricing calls are independent.
 *
 * Why do we need it?
 * Start product and price lookups before waiting.
 *
 * How does it work internally?
 * Submitting both before joining overlaps their simulated network waits.
 *
 * Step-by-step execution:
 * 1. Start product and price lookups before waiting.
 * 2. Combine their values.
 * 3. Return the product summary.
 *
 * Architecture diagram:
 * <pre>{@code
 * Product API -> workers -> product + pricing -> combined view
 * }</pre>
 *
 * Real-world use case: Process service requests with explicit resource limits.
 *
 * Advantages: A continuation becomes runnable when its inputs are available.
 *
 * Disadvantages: A blocking continuation can occupy the thread completing its source.
 *
 * Common mistakes: Assuming every stage automatically uses the source's executor.
 *
 * Product and pricing can overlap. Give each client the remaining request budget and choose a
 * stale-price policy if pricing fails. Bound simultaneous lookups to each dependency.
 *
 * Interview questions: What controls parallel product service calls in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] book costs 25
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P01_ParallelProductServiceCalls {
    public static void main(String[] args) throws Exception {
        // Start product and price lookups before waiting.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var product = CompletableFuture.supplyAsync(() -> io("book"), pool);
            var price = CompletableFuture.supplyAsync(() -> io("25"), pool);
            log(product.thenCombine(price, (name, cost) -> name + " costs " + cost).join());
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
