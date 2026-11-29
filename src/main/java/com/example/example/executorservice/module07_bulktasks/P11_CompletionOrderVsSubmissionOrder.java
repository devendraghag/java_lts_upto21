package com.example.example.executorservice.module07_bulktasks;

import java.util.concurrent.*;

/**
 * Topic: Completion Order Vs Submission Order
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Holding the first submission behind a gate makes the second result available first.
 *
 * Why do we need it?
 * Stream independent results as they become available.
 *
 * How does it work internally?
 * Holding the first submission behind a gate makes the second result available first.
 *
 * Step-by-step execution:
 * 1. Block the first submission.
 * 2. Take the second result first.
 * 3. Release and collect the first submission.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> group of tasks -> result collector
 * }</pre>
 *
 * Real-world use case: Query multiple replicas or gather batch results.
 *
 * Advantages: A slow early submission cannot block consumption of a later result.
 *
 * Disadvantages: The collector must still handle failures and count completions.
 *
 * Common mistakes: Confusing the first completed result with the first successful result.
 *
 * Interview questions: How can you prove completion order differs from submission order?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] submitted second
 * [main] submitted first
 * </pre>
 * The gate guarantees that the second submission is collected first.
 */
public class P11_CompletionOrderVsSubmissionOrder {
    public static void main(String[] args) throws Exception {
        // Block the first submission.
        try (var pool = Executors.newFixedThreadPool(2)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            var answers = new ExecutorCompletionService<String>(pool);
            answers.submit(() -> { await(release); return "submitted first"; });
            answers.submit(() -> "submitted second");
            try { log(answers.take().get()); } finally { release.countDown(); }
            log(answers.take().get());
        }
    }

    private static void await(CountDownLatch gate) {
        try {
            if (!gate.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Gate timed out");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
