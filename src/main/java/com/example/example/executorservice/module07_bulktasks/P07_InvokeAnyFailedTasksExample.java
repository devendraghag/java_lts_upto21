package com.example.example.executorservice.module07_bulktasks;

import java.util.List;
import java.io.IOException;
import java.util.concurrent.*;

/**
 * Topic: Invoke Any Failed Tasks
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * If every task fails invokeAny reports ExecutionException instead of a result.
 *
 * Why do we need it?
 * Race interchangeable read-only replicas.
 *
 * How does it work internally?
 * If every task fails invokeAny reports ExecutionException instead of a result.
 *
 * Step-by-step execution:
 * 1. Fail every candidate.
 * 2. Wait for a successful result.
 * 3. Inspect the failure when none succeeds.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> group of tasks -> result collector
 * }</pre>
 *
 * Real-world use case: Query multiple replicas or gather batch results.
 *
 * Advantages: A single successful reply can satisfy the caller.
 *
 * Disadvantages: Losers may have started side effects before cancellation.
 *
 * Common mistakes: Using a replica race for non-idempotent writes.
 *
 * Interview questions: What if every invokeAny candidate fails?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] java.io.IOException: offline
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P07_InvokeAnyFailedTasksExample {
    public static void main(String[] args) throws Exception {
        // Fail every candidate.
        try (var pool = Executors.newFixedThreadPool(2)) {
            List<Callable<String>> calls = List.of(() -> { throw new IOException("offline"); });
            try { log(pool.invokeAny(calls)); }
            catch (ExecutionException failed) { log(failed.getCause()); }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
