package com.example.example.executorservice.module17_performance;

import java.util.Collections;
import java.util.concurrent.*;

/**
 * Topic: Thread Pool Throughput
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Throughput divides completed work by elapsed seconds.
 *
 * Why do we need it?
 * Collect independent batch results in input order.
 *
 * How does it work internally?
 * Record failures and tail latency as well in production.
 *
 * Step-by-step execution:
 * 1. Complete a known number of calls.
 * 2. Measure batch elapsed time.
 * 3. Divide completions by elapsed seconds.
 *
 * Architecture diagram:
 * <pre>{@code
 * Workload -> executor -> sample -> interpretation
 * }</pre>
 *
 * Real-world use case: Tune capacity using measured service behavior.
 *
 * Advantages: One call establishes a group completion boundary.
 *
 * Disadvantages: A slow member can delay access to the returned group.
 *
 * Common mistakes: Assuming each Future succeeded because invokeAll returned.
 *
 * Interview questions: How do you calculate observed throughput?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] tasks/second=62.636194575580284
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P11_ThreadPoolThroughput {
    public static void main(String[] args) throws Exception {
        // Complete a known number of calls.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var tasks = Collections.<Callable<String>>nCopies(20, () -> io("done"));
            long start = System.nanoTime();
            int completed = pool.invokeAll(tasks).size();
            double seconds = (System.nanoTime() - start) / 1_000_000_000.0;
            log("tasks/second=" + completed / seconds);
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
