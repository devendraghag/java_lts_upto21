package com.example.example.executorservice.module17_performance;

import java.util.concurrent.*;

/**
 * Topic: Thread Creation Overhead
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Compare end-to-end starts and joins with submissions and gets.
 *
 * Why do we need it?
 * Compare elapsed time for alternative execution strategies.
 *
 * How does it work internally?
 * Allocation and synchronization differ, so this is an illustration.
 *
 * Step-by-step execution:
 * 1. Time thirty thread starts and joins.
 * 2. Repeat with serial submissions and gets.
 * 3. Compare end-to-end costs.
 *
 * Architecture diagram:
 * <pre>{@code
 * Workload -> executor -> sample -> interpretation
 * }</pre>
 *
 * Real-world use case: Tune capacity using measured service behavior.
 *
 * Advantages: A monotonic elapsed clock is suitable for measuring intervals.
 *
 * Disadvantages: JIT, GC, scheduling and startup can dominate short measurements.
 *
 * Common mistakes: Publishing one run as a production throughput guarantee.
 *
 * Interview questions: What controls thread creation overhead in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 30 starts and joins, ns=115712200
 * [main] 30 submissions and gets, ns=44100400
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P06_ThreadCreationOverhead {
    public static void main(String[] args) throws Exception {
        // Time thirty thread starts and joins.
        long start = System.nanoTime();
        for (int i = 0; i < 30; i++) {
            Thread worker = Thread.ofPlatform().start(() -> {});
            worker.join();
        }
        log("30 starts and joins, ns=" + (System.nanoTime() - start));
        try (var pool = Executors.newSingleThreadExecutor()) {
            long poolStart = System.nanoTime();
            for (int i = 0; i < 30; i++) pool.submit(() -> {}).get();
            log("30 submissions and gets, ns=" + (System.nanoTime() - poolStart));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
