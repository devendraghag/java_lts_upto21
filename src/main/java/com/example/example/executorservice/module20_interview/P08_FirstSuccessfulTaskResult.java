package com.example.example.executorservice.module20_interview;

import java.util.List;
import java.io.IOException;
import java.util.concurrent.*;

/**
 * Topic: First Successful Task Result
 *
 * Difficulty: Advanced
 *
 * What is it?
 * invokeAny skips failed candidates and returns a successful value.
 *
 * Why do we need it?
 * Return the first successful replica reply.
 *
 * How does it work internally?
 * invokeAny skips failed candidates and returns a successful value.
 *
 * Step-by-step execution:
 * 1. Race a failing and a healthy replica.
 * 2. Skip the failed candidate.
 * 3. Return the first successful reply.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: inspect completion-service results until one succeeds.
 *
 * Advantages: A single successful reply can satisfy the caller.
 *
 * Disadvantages: Losers may have started side effects before cancellation.
 *
 * Common mistakes: Using a replica race for non-idempotent writes.
 *
 * Interview questions: Return the first successful replica reply. Follow-up: What should happen
 * when every replica fails?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] west
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P08_FirstSuccessfulTaskResult {
    public static void main(String[] args) throws Exception {
        // Race a failing and a healthy replica.
        try (var pool = Executors.newFixedThreadPool(2)) {
            List<Callable<String>> replicas = List.of(
                    () -> { throw new IOException("east offline"); }, () -> io("west"));
            log(pool.invokeAny(replicas, 2, TimeUnit.SECONDS));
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
