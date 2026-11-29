package com.example.example.executorservice.module17_performance;

import java.util.ArrayList;
import java.util.stream.IntStream;
import java.util.concurrent.*;

/**
 * Topic: CPUIntensive Thread Pool
 *
 * Difficulty: Advanced
 *
 * What is it?
 * CPU-heavy tasks need runnable cores.
 *
 * Why do we need it?
 * Tune capacity using measured service behavior.
 *
 * How does it work internally?
 * Start testing near available processor count and cap the demonstration at four.
 *
 * Step-by-step execution:
 * 1. Choose a core-aware worker bound.
 * 2. Submit CPU reductions.
 * 3. Collect their results.
 *
 * Architecture diagram:
 * <pre>{@code
 * Workload -> executor -> sample -> interpretation
 * }</pre>
 *
 * Real-world use case: Tune capacity using measured service behavior.
 *
 * Advantages: Metrics expose pressure and trends.
 *
 * Disadvantages: Snapshots and short timings have limited precision.
 *
 * Common mistakes: Treating a single timing as a benchmark.
 *
 * Interview questions: Where should CPU pool sizing experiments start?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 4999950000
 * [main] 4999950000
 * [main] 4999950000
 * [main] 4999950000
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P02_CPUIntensiveThreadPool {
    public static void main(String[] args) throws Exception {
        // Choose a core-aware worker bound.
        try (var pool = Executors.newFixedThreadPool(Math.min(4, Runtime.getRuntime().availableProcessors()))) {
            var results = new ArrayList<Future<Long>>();
            for (int i = 0; i < 4; i++) results.add(pool.submit(() -> IntStream.range(0, 100000).asLongStream().sum()));
            for (var result : results) log(result.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
