package com.example.example.executorservice.module07_bulktasks;

import java.util.List;
import java.io.IOException;
import java.util.concurrent.*;

/**
 * Topic: Invoke All Exception Handling
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A failed task does not invalidate sibling results.
 *
 * Why do we need it?
 * Collect independent batch results in input order.
 *
 * How does it work internally?
 * Observe each Future individually.
 *
 * Step-by-step execution:
 * 1. Submit one healthy and one failed call.
 * 2. Read each Future separately.
 * 3. Keep the healthy result.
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
 * Interview questions: How can you collect good results from a partially failed batch?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] ok
 * [main] java.io.IOException: offline
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P04_InvokeAllExceptionHandling {
    public static void main(String[] args) throws Exception {
        // Submit one healthy and one failed call.
        try (var pool = Executors.newFixedThreadPool(2)) {
            List<Callable<String>> calls = List.of(() -> "ok", () -> { throw new IOException("offline"); });
            for (var reply : pool.invokeAll(calls)) {
                try { log(reply.get()); } catch (ExecutionException failed) { log(failed.getCause()); }
            }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
