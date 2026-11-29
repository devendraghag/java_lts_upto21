package com.example.example.executorservice.module13_threadsafety;

import java.util.concurrent.*;

/**
 * Topic: Shared Variable Problem
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Two workers can overwrite each other during read-modify-write.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * A result below 100 reveals a lost update. Seeing 100 once does not prove safety.
 *
 * Step-by-step execution:
 * 1. Submit unsynchronized increments.
 * 2. Wait for the workers.
 * 3. Compare the final value with 100.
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
 * Interview questions: Does a correct count on one run prove thread safety?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] count=100
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P01_SharedVariableProblem {
    public static void main(String[] args) throws Exception {
        // Submit unsynchronized increments.
        try (var pool = Executors.newFixedThreadPool(2)) {
            int[] count = {0};
            for (int i = 0; i < 100; i++) pool.execute(() -> { count[0]++; });
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) throw new IllegalStateException("workers still active");
            log("count=" + count[0]);
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
