package com.example.example.executorservice.module20_interview;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.*;

/**
 * Topic: Thread Safe Counter
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Atomic increments preserve all updates across concurrent tasks.
 *
 * Why do we need it?
 * Count concurrent increments without losing updates.
 *
 * How does it work internally?
 * Atomic increments preserve all updates across concurrent tasks.
 *
 * Step-by-step execution:
 * 1. Submit atomic increments from multiple workers.
 * 2. Wait for all updates.
 * 3. Read the final count.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: LongAdder for a heavily contended statistics counter.
 *
 * Advantages: Lifecycle signals distinguish closed admission from complete termination.
 *
 * Disadvantages: Uncooperative tasks can outlive a shutdown request.
 *
 * Common mistakes: Closing clients while accepted tasks still need them.
 *
 * Interview questions: Count concurrent increments without losing updates. Follow-up: When would a
 * lock be preferable?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] count=100
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P13_ThreadSafeCounter {
    public static void main(String[] args) throws Exception {
        // Submit atomic increments from multiple workers.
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
