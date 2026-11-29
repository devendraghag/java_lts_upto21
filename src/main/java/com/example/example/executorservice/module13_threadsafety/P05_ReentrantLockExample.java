package com.example.example.executorservice.module13_threadsafety;

import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.*;

/**
 * Topic: Reentrant Lock
 *
 * Difficulty: Advanced
 *
 * What is it?
 * ReentrantLock protects a critical section.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * Release it in finally when the section throws.
 *
 * Step-by-step execution:
 * 1. Acquire the lock around each increment.
 * 2. Release it in finally.
 * 3. Read the protected result.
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
 * Interview questions: What controls reentrant lock in this program? Which assumption about
 * execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] count=100
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P05_ReentrantLockExample {
    public static void main(String[] args) throws Exception {
        // Acquire the lock around each increment.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var lock = new ReentrantLock();
            int[] count = {0};
            for (int i = 0; i < 100; i++) pool.execute(() -> { lock.lock(); try { count[0]++; } finally { lock.unlock(); } });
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
