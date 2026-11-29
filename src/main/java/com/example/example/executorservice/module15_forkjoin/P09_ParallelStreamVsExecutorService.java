package com.example.example.executorservice.module15_forkjoin;

import java.util.stream.IntStream;
import java.util.concurrent.*;

/**
 * Topic: Parallel Stream Vs Executor Service
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Parallel streams partition a reduction internally.
 *
 * Why do we need it?
 * Divide CPU work into independent ranges.
 *
 * How does it work internally?
 * Explicit submissions give the caller control of partitions and executor ownership.
 *
 * Step-by-step execution:
 * 1. Reduce a parallel stream.
 * 2. Run an explicit two-part reduction.
 * 3. Compare returned totals.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> split -> worker deques -> join -> result
 * }</pre>
 *
 * Real-world use case: Divide CPU work into independent ranges.
 *
 * Advantages: Idle workers can steal available subtasks.
 *
 * Disadvantages: Splitting tiny jobs can cost more than useful work.
 *
 * Common mistakes: Blocking workers while runnable work waits.
 *
 * Interview questions: What controls parallel stream vs executor service in this program? Which
 * part would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 5050
 * [main] 5050
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P09_ParallelStreamVsExecutorService {
    public static void main(String[] args) throws Exception {
        // Reduce a parallel stream.
        try (var pool = Executors.newFixedThreadPool(2)) {
            log(IntStream.rangeClosed(1, 100).parallel().sum());
            var left = pool.submit(() -> IntStream.rangeClosed(1, 50).sum());
            var right = pool.submit(() -> IntStream.rangeClosed(51, 100).sum());
            log(left.get() + right.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
