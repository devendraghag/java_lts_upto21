package com.example.example.executorservice.module07_bulktasks;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Invoke All Vs Invoke Any
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Use all when every response matters.
 *
 * Why do we need it?
 * Race interchangeable read-only replicas.
 *
 * How does it work internally?
 * Use any when successful results are interchangeable.
 *
 * Step-by-step execution:
 * 1. Run one batch to completion.
 * 2. Race another batch.
 * 3. Compare result cardinality.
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
 * Interview questions: What controls invoke all vs invoke any in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] all=2
 * [main] winner=west
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P08_InvokeAllVsInvokeAny {
    public static void main(String[] args) throws Exception {
        // Run one batch to completion.
        try (var pool = Executors.newFixedThreadPool(2)) {
            List<Callable<String>> replicas = List.of(() -> io("east"), () -> "west");
            log("all=" + pool.invokeAll(replicas).size());
            log("winner=" + pool.invokeAny(replicas));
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
