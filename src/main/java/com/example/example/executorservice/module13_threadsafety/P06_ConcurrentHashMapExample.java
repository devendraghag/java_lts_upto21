package com.example.example.executorservice.module13_threadsafety;

import java.util.concurrent.*;

/**
 * Topic: Concurrent Hash Map
 *
 * Difficulty: Advanced
 *
 * What is it?
 * ConcurrentHashMap.merge atomically updates one key.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * Separate get and put calls can lose updates.
 *
 * Step-by-step execution:
 * 1. Merge each order into one shared key.
 * 2. Wait for completion.
 * 3. Read the aggregate.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task A / Task B -> shared state -> observation
 * }</pre>
 *
 * Real-world use case: Protect shared application state under load.
 *
 * Advantages: Lifecycle signals distinguish closed admission from complete termination.
 *
 * Disadvantages: Uncooperative tasks can outlive a shutdown request.
 *
 * Common mistakes: Closing clients while accepted tasks still need them.
 *
 * Interview questions: How should multiple workers increment one map key?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] count=100
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P06_ConcurrentHashMapExample {
    public static void main(String[] args) throws Exception {
        // Merge each order into one shared key.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var counts = new ConcurrentHashMap<String, Integer>();
            for (int i = 0; i < 100; i++) pool.execute(() -> { counts.merge("orders", 1, Integer::sum); });
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) throw new IllegalStateException("workers still active");
            log("count=" + counts.get("orders"));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
