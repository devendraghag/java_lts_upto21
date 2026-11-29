package com.example.example.executorservice.module18_realtime;

import java.util.concurrent.atomic.AtomicInteger;
import java.io.IOException;
import java.util.concurrent.*;

/**
 * Topic: Retry With Backoff
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A capped retry budget and increasing backoff reduce repeated pressure.
 *
 * Why do we need it?
 * Simulate two transient failures.
 *
 * How does it work internally?
 * Retry only transient failures on safe or idempotent operations.
 *
 * Step-by-step execution:
 * 1. Simulate two transient failures.
 * 2. Back off with a growing delay.
 * 3. Stop on success or the attempt limit.
 *
 * Architecture diagram:
 * <pre>{@code
 * Request -> attempt -> transient error -> backoff -> next attempt
 * }</pre>
 *
 * Real-world use case: Process service requests with explicit resource limits.
 *
 * Advantages: Atomic operations protect individual updates across concurrent callers.
 *
 * Disadvantages: Atomicity of one update does not protect multi-step invariants.
 *
 * Common mistakes: Replacing one atomic update with separate read and write calls.
 *
 * Attempts for one operation must remain sequential. Retry only classified transient errors
 * within one deadline. Backoff sleeping occupies a platform worker in this small simulation.
 *
 * Interview questions: What controls retry with backoff in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] ok after 3
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P18_RetryWithBackoffExample {
    public static void main(String[] args) throws Exception {
        // Simulate two transient failures.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var attempts = new AtomicInteger();
            var answer = pool.submit(() -> {
                for (int attempt = 1; ; attempt++) {
                    try {
                        if (attempts.incrementAndGet() < 3) throw new IOException("transient");
                        return "ok after " + attempt;
                    } catch (IOException temporary) {
                        if (attempt == 3) throw temporary;
                        TimeUnit.MILLISECONDS.sleep(10L << (attempt - 1));
                    }
                }
            });
            log(answer.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
