package com.example.example.executorservice.module20_interview;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Parallel Api Aggregation
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Three independent service lookups are submitted before collecting the combined response.
 *
 * Why do we need it?
 * Aggregate three independent API results in one response.
 *
 * How does it work internally?
 * Three independent service lookups are submitted before collecting the combined response.
 *
 * Step-by-step execution:
 * 1. Submit lookups before waiting.
 * 2. Read their typed handles.
 * 3. Assemble the API response.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: allOf with per-dependency deadlines.
 *
 * Advantages: Small inputs make correctness easy to check.
 *
 * Disadvantages: Production workloads need independent capacity tests.
 *
 * Common mistakes: Relying on timing to enforce ordering.
 *
 * Interview questions: Aggregate three independent API results in one response. Follow-up: Which
 * fields can tolerate cached data?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] [book, in stock, 25 USD]
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P18_ParallelApiAggregation {
    public static void main(String[] args) throws Exception {
        // Submit lookups before waiting.
        try (var pool = Executors.newFixedThreadPool(2)) {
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
