package com.example.example.executorservice.module07_bulktasks;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Invoke All Multiple Results
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * The returned list follows input order even when the faster replica finishes second in the list.
 *
 * Why do we need it?
 * Collect independent batch results in input order.
 *
 * How does it work internally?
 * The returned list follows input order even when the faster replica finishes second in the list.
 *
 * Step-by-step execution:
 * 1. Submit the two calls together.
 * 2. Iterate the returned list.
 * 3. Read results in input order.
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
 * Interview questions: In what order does invokeAll return its handles?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] east
 * [main] west
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P02_InvokeAllMultipleResults {
    public static void main(String[] args) throws Exception {
        // Submit the two calls together.
        try (var pool = Executors.newFixedThreadPool(2)) {
            List<Callable<String>> replicas = List.of(() -> io("east"), () -> "west");
            for (var reply : pool.invokeAll(replicas)) log(reply.get());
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
