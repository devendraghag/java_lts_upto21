package com.example.example.executorservice.module20_interview;

import java.util.List;
import java.util.stream.IntStream;
import java.util.concurrent.*;

/**
 * Topic: Find Sum Using Callable
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Partition a range and reduce the returned subtotals on the caller.
 *
 * Why do we need it?
 * Find a range sum using Callable.
 *
 * How does it work internally?
 * Partition a range and reduce the returned subtotals on the caller.
 *
 * Step-by-step execution:
 * 1. Split a range into halves.
 * 2. Compute the two sums.
 * 3. Add the returned values.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: recursive ForkJoinTask for much larger ranges.
 *
 * Advantages: One call establishes a group completion boundary.
 *
 * Disadvantages: A slow member can delay access to the returned group.
 *
 * Common mistakes: Assuming each Future succeeded because invokeAll returned.
 *
 * Interview questions: Find a range sum using Callable. Follow-up: When can a subtotal overflow
 * int?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 55
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P03_FindSumUsingCallable {
    public static void main(String[] args) throws Exception {
        // Split a range into halves.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Callable<Integer> left = () -> IntStream.rangeClosed(1, 5).sum();
            Callable<Integer> right = () -> IntStream.rangeClosed(6, 10).sum();
            int sum = 0;
            for (var part : pool.invokeAll(List.of(left, right))) sum += part.get();
            log(sum);
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
