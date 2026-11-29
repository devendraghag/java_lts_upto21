package com.example.example.executorservice.module17_performance;

import java.util.concurrent.*;

/**
 * Topic: Task Execution Time Monitoring
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Submission, start and finish timestamps separate scheduling delay from time spent in the task.
 *
 * Why do we need it?
 * Compare elapsed time for alternative execution strategies.
 *
 * How does it work internally?
 * Submission, start and finish timestamps separate scheduling delay from time spent in the task.
 *
 * Step-by-step execution:
 * 1. Timestamp submission, start and finish.
 * 2. Subtract adjacent timestamps.
 * 3. Read queue and service intervals separately.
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
 * Interview questions: What controls task execution time monitoring in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] queue ns=14055400 service ns=35794700
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P10_TaskExecutionTimeMonitoring {
    public static void main(String[] args) throws Exception {
        // Timestamp submission, start and finish.
        try (var pool = Executors.newFixedThreadPool(2)) {
            long submitted = System.nanoTime();
            pool.submit(() -> {
                long started = System.nanoTime();
                io("reply");
                long finished = System.nanoTime();
                log("queue ns=" + (started - submitted) + " service ns=" + (finished - started));
            }).get();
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
