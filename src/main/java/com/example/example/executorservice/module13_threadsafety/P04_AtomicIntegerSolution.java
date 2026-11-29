package com.example.example.executorservice.module13_threadsafety;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.*;

/**
 * Topic: Atomic Integer Solution
 *
 * Difficulty: Advanced
 *
 * What is it?
 * AtomicInteger performs an indivisible increment with visibility across threads.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * AtomicInteger performs an indivisible increment with visibility across threads.
 *
 * Step-by-step execution:
 * 1. Issue atomic increments.
 * 2. Wait for completion.
 * 3. Read the exact count.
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
 * Interview questions: What controls atomic integer solution in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] count=100
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P04_AtomicIntegerSolution {
    public static void main(String[] args) throws Exception {
        // Issue atomic increments.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var count = new AtomicInteger();
            for (int i = 0; i < 100; i++) pool.execute(() -> { count.incrementAndGet(); });
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) throw new IllegalStateException("workers still active");
            log("count=" + count.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
