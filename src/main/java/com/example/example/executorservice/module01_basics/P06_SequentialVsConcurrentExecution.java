package com.example.example.executorservice.module01_basics;

import java.util.concurrent.*;

/**
 * Topic: Sequential Vs Concurrent Execution
 *
 * Difficulty: Beginner
 *
 * What is it?
 * Independent simulated calls can overlap their waiting time.
 *
 * Why do we need it?
 * Compare elapsed time for alternative execution strategies.
 *
 * How does it work internally?
 * Both measurements end after all four calls finish.
 *
 * Step-by-step execution:
 * 1. Run four simulated waits on main.
 * 2. Submit four equivalent waits to two workers.
 * 3. Compare elapsed intervals after completion.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task -> Thread.start -> run -> join
 * }</pre>
 *
 * Real-world use case: Run independent reports.
 *
 * Advantages: A monotonic elapsed clock is suitable for measuring intervals.
 *
 * Disadvantages: JIT, GC, scheduling and startup can dominate short measurements.
 *
 * Common mistakes: Publishing one run as a production throughput guarantee.
 *
 * Interview questions: What controls sequential vs concurrent execution in this program? Which
 * part would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] sequential ns=122397200
 * [main] concurrent ns=72924300
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P06_SequentialVsConcurrentExecution {
    public static void main(String[] args) throws Exception {
        // Run four simulated waits on main.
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
