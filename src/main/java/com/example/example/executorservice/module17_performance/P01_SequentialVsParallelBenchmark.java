package com.example.example.executorservice.module17_performance;

import java.util.concurrent.*;

/**
 * Topic: Sequential Vs Parallel Benchmark
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Time four independent simulated waits sequentially and concurrently with nanoTime.
 *
 * Why do we need it?
 * Compare elapsed time for alternative execution strategies.
 *
 * How does it work internally?
 * Scheduling and JVM warm-up affect the measured elapsed intervals.
 *
 * Step-by-step execution:
 * 1. Time four sequential calls.
 * 2. Repeat with two pool workers.
 * 3. Compare the two elapsed measurements.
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
 * Interview questions: What controls sequential vs parallel benchmark in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] sequential ns=125987000
 * [main] concurrent ns=69279500
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P01_SequentialVsParallelBenchmark {
    public static void main(String[] args) throws Exception {
        // Time four sequential calls.
        long start = System.nanoTime();
        for (int i = 0; i < 4; i++) io("reply");
        log("sequential ns=" + (System.nanoTime() - start));
        start = System.nanoTime();
        try (var pool = Executors.newFixedThreadPool(2)) {
            for (int i = 0; i < 4; i++) pool.execute(() -> io("reply"));
        }
        log("concurrent ns=" + (System.nanoTime() - start));
    }

    // Stand-in for a blocking downstream call. No network access is needed.
    private static String io(String result) {
        try {
            Thread.sleep(20);
            return result;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new CancellationException("Call interrupted");
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
