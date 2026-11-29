package com.example.example.executorservice.module07_bulktasks;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Invoke Any Basic
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * invokeAny returns one successful answer and attempts to cancel unfinished competitors.
 *
 * Why do we need it?
 * Race interchangeable read-only replicas.
 *
 * How does it work internally?
 * invokeAny returns one successful answer and attempts to cancel unfinished competitors.
 *
 * Step-by-step execution:
 * 1. Race equivalent lookups.
 * 2. Accept one successful reply.
 * 3. Let invokeAny cancel unfinished work.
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
 * Interview questions: Which bulk method fits equivalent read replicas?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] west
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P05_InvokeAnyBasicExample {
    public static void main(String[] args) throws Exception {
        // Race equivalent lookups.
        try (var pool = Executors.newFixedThreadPool(2)) {
            List<Callable<String>> replicas = List.of(() -> io("east"), () -> "west");
            log(pool.invokeAny(replicas));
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
