package com.example.example.executorservice.module07_bulktasks;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Invoke All Basic
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Untimed invokeAll waits until every submitted task completes.
 *
 * Why do we need it?
 * Collect independent batch results in input order.
 *
 * How does it work internally?
 * Untimed invokeAll waits until every submitted task completes.
 *
 * Step-by-step execution:
 * 1. Build calls to two replicas.
 * 2. Wait for the whole group.
 * 3. Count the returned handles.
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
 * Interview questions: What controls invoke all basic in this program? Which part would you change
 * for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] finished=2
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P01_InvokeAllBasicExample {
    public static void main(String[] args) throws Exception {
        // Build calls to two replicas.
        try (var pool = Executors.newFixedThreadPool(2)) {
            List<Callable<String>> replicas = List.of(() -> io("east"), () -> "west");
            log("finished=" + pool.invokeAll(replicas).size());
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
