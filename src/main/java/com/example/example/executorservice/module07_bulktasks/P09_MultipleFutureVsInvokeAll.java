package com.example.example.executorservice.module07_bulktasks;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.*;

/**
 * Topic: Multiple Future Vs Invoke All
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Individual submissions return immediately.
 *
 * Why do we need it?
 * Collect independent batch results in input order.
 *
 * How does it work internally?
 * invokeAll provides a group completion boundary.
 *
 * Step-by-step execution:
 * 1. Submit individual calls and retain handles.
 * 2. Read one result.
 * 3. Compare this with waiting on an entire batch.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> group of tasks -> result collector
 * }</pre>
 *
 * Real-world use case: Query multiple replicas or gather batch results.
 *
 * Advantages: One call establishes a group completion boundary.
 *
 * Disadvantages: A slow member can delay access to the returned group.
 *
 * Common mistakes: Assuming each Future succeeded because invokeAll returned.
 *
 * Interview questions: What controls multiple future vs invoke all in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] individual=east
 * [main] bulk finished=2
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P09_MultipleFutureVsInvokeAll {
    public static void main(String[] args) throws Exception {
        // Submit individual calls and retain handles.
        try (var pool = Executors.newFixedThreadPool(2)) {
            List<Callable<String>> replicas = List.of(() -> io("east"), () -> "west");
            var handles = new ArrayList<Future<String>>();
            for (var call : replicas) handles.add(pool.submit(call));
            log("individual=" + handles.getFirst().get());
            log("bulk finished=" + pool.invokeAll(replicas).size());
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
