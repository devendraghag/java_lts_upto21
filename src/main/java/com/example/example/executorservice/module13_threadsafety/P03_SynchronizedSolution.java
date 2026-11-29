package com.example.example.executorservice.module13_threadsafety;

import java.util.concurrent.*;

/**
 * Topic: Synchronized Solution
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A shared monitor serializes the complete read-modify-write operation.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * A shared monitor serializes the complete read-modify-write operation.
 *
 * Step-by-step execution:
 * 1. Protect each increment with a common monitor.
 * 2. Wait for the workers.
 * 3. Check the total.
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
 * Interview questions: What controls synchronized solution in this program? Which assumption about
 * execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] count=100
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P03_SynchronizedSolution {
    public static void main(String[] args) throws Exception {
        // Protect each increment with a common monitor.
        try (var pool = Executors.newFixedThreadPool(2)) {
            int[] count = {0};
            for (int i = 0; i < 100; i++) pool.execute(() -> { synchronized (count) { count[0]++; } });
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
