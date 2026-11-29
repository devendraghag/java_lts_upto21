package com.example.example.executorservice.module17_performance;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Platform Vs Virtual Performance
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A fixed pool bounds overlapping waits.
 *
 * Why do we need it?
 * Compare elapsed time for alternative execution strategies.
 *
 * How does it work internally?
 * Virtual threads can raise concurrency but cannot bypass real resource limits. Compare measured
 * elapsed times.
 *
 * Step-by-step execution:
 * 1. Run the same waits on both executors.
 * 2. Wait for all work in each run.
 * 3. Compare actual timings.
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
 * Interview questions: What controls platform vs virtual performance in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] virtual=false measured ns=174794900
 * [main] virtual=true measured ns=87515300
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P14_PlatformVsVirtualPerformance {
    public static void main(String[] args) throws Exception {
        // Run the same waits on both executors.
        for (boolean virtual : List.of(false, true)) {
            long start = System.nanoTime();
            try (var pool = virtual ? Executors.newVirtualThreadPerTaskExecutor() : Executors.newFixedThreadPool(10)) {
                for (int i = 0; i < 40; i++) pool.execute(() -> io("reply"));
            }
            log("virtual=" + virtual + " measured ns=" + (System.nanoTime() - start));
        }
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
