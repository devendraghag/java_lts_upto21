package com.example.example.executorservice.module16_virtualthreads;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Fixed Pool Vs Virtual Thread Executor
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Forty simulated waits require at least four waves on ten fixed workers.
 *
 * Why do we need it?
 * Compare elapsed time for alternative execution strategies.
 *
 * How does it work internally?
 * Virtual threads can overlap more waits if the downstream permits. Times printed are actual
 * measurements.
 *
 * Step-by-step execution:
 * 1. Time forty waits on ten workers.
 * 2. Time the same workload on virtual threads.
 * 3. Compare measured elapsed intervals.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task -> virtual thread -> JVM scheduler -> carrier
 * }</pre>
 *
 * Real-world use case: Handle many concurrent blocking requests.
 *
 * Advantages: A monotonic elapsed clock is suitable for measuring intervals.
 *
 * Disadvantages: JIT, GC, scheduling and startup can dominate short measurements.
 *
 * Common mistakes: Publishing one run as a production throughput guarantee.
 *
 * Interview questions: What controls fixed pool vs virtual thread executor in this program? Which
 * part would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] virtual=false measured ns=163317200
 * [main] virtual=true measured ns=90978100
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P08_FixedPoolVsVirtualThreadExecutor {
    public static void main(String[] args) throws Exception {
        // Time forty waits on ten workers.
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
