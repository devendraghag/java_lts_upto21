package com.example.example.executorservice.module18_realtime;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Payment Processing Simulation
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A shared idempotency key coalesces duplicate local payments.
 *
 * Why do we need it?
 * Submit two calls with the same order ID.
 *
 * How does it work internally?
 * Real payment systems require durable deduplication across restarts.
 *
 * Step-by-step execution:
 * 1. Submit two calls with the same order ID.
 * 2. Compute its receipt once.
 * 3. Count distinct simulated payments.
 *
 * Architecture diagram:
 * <pre>{@code
 * Payment requests -> workers -> keyed receipt map -> one receipt per order
 * }</pre>
 *
 * Real-world use case: Process service requests with explicit resource limits.
 *
 * Advantages: One call establishes a group completion boundary.
 *
 * Disadvantages: A slow member can delay access to the returned group.
 *
 * Common mistakes: Assuming each Future succeeded because invokeAll returned.
 *
 * Concurrent submissions with one key share a simulated receipt. A real payment timeout can
 * leave the outcome unknown. Reconcile by key before retrying and limit concurrent provider
 * calls.
 *
 * Interview questions: How should repeated payment requests share a result?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] receipt-order-7
 * [main] receipt-order-7
 * [main] distinct payments=1
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P05_PaymentProcessingSimulation {
    public static void main(String[] args) throws Exception {
        // Submit two calls with the same order ID.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var receipts = new ConcurrentHashMap<String, String>();
            Callable<String> charge = () -> receipts.computeIfAbsent("order-7", id -> "receipt-" + id);
            for (var result : pool.invokeAll(List.of(charge, charge))) log(result.get());
            log("distinct payments=" + receipts.size());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
