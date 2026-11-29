package com.example.example.executorservice.module17_performance;

import java.util.List;
import java.util.Collections;
import java.util.concurrent.*;

/**
 * Topic: IOIntensive Thread Pool
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Blocked workers leave CPU time available.
 *
 * Why do we need it?
 * Collect independent batch results in input order.
 *
 * How does it work internally?
 * Overlapping waits can help until connection, memory or downstream capacity runs out.
 *
 * Step-by-step execution:
 * 1. Submit twelve simulated reads.
 * 2. Wait for the group.
 * 3. Measure elapsed time for the batch.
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
 * Interview questions: What controls iointensive thread pool in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 12 simulated reads, ns=129328400
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P03_IOIntensiveThreadPool {
    public static void main(String[] args) throws Exception {
        // Submit twelve simulated reads.
        try (var pool = Executors.newFixedThreadPool(4)) {
            long start = System.nanoTime();
            List<Callable<String>> calls = Collections.nCopies(12, () -> io("reply"));
            pool.invokeAll(calls);
            log("12 simulated reads, ns=" + (System.nanoTime() - start));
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
