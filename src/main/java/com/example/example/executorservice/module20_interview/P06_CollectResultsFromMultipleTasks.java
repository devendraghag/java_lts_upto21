package com.example.example.executorservice.module20_interview;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Collect Results From Multiple Tasks
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Keep typed Future handles and read their values after submission.
 *
 * Why do we need it?
 * Collect the product, inventory and price returned by independent tasks.
 *
 * How does it work internally?
 * Keep typed Future handles and read their values after submission.
 *
 * Step-by-step execution:
 * 1. Submit the independent service calls.
 * 2. Retain their result handles.
 * 3. Collect the combined values.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: use a completion service to consume whichever finishes first.
 *
 * Advantages: Small inputs make correctness easy to check.
 *
 * Disadvantages: Production workloads need independent capacity tests.
 *
 * Common mistakes: Relying on timing to enforce ordering.
 *
 * Interview questions: Collect the product, inventory and price returned by independent tasks.
 * Follow-up: How would you handle one missing field?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] [book, in stock, 25 USD]
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P06_CollectResultsFromMultipleTasks {
    public static void main(String[] args) throws Exception {
        // Submit the independent service calls.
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
