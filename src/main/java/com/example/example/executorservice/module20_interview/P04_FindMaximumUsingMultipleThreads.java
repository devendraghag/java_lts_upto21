package com.example.example.executorservice.module20_interview;

import java.util.List;
import java.util.Collections;
import java.util.concurrent.*;

/**
 * Topic: Find Maximum Using Multiple Threads
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Independent partitions compute local maxima.
 *
 * Why do we need it?
 * Find the maximum using two worker threads.
 *
 * How does it work internally?
 * The maximum of the partial answers is the global maximum.
 *
 * Step-by-step execution:
 * 1. Find the maximum in each half.
 * 2. Read both Futures.
 * 3. Choose the larger answer.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: parallel stream reduction. Define an empty-input policy.
 *
 * Advantages: Small inputs make correctness easy to check.
 *
 * Disadvantages: Production workloads need independent capacity tests.
 *
 * Common mistakes: Relying on timing to enforce ordering.
 *
 * Interview questions: Find the maximum using two worker threads. Follow-up: What result should an
 * empty input produce?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 9
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P04_FindMaximumUsingMultipleThreads {
    public static void main(String[] args) throws Exception {
        // Find the maximum in each half.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var numbers = List.of(3, 9, -4, 8);
            var left = pool.submit(() -> Collections.max(numbers.subList(0, 2)));
            var right = pool.submit(() -> Collections.max(numbers.subList(2, 4)));
            log(Math.max(left.get(), right.get()));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
