package com.example.example.executorservice.module20_interview;

import java.util.concurrent.*;

/**
 * Topic: First Completed Task Result
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A completion service returns the first completed Future, which may hold a failure.
 *
 * Why do we need it?
 * Return the first completed result regardless of submission order.
 *
 * How does it work internally?
 * A completion service returns the first completed Future, which may hold a failure.
 *
 * Step-by-step execution:
 * 1. Gate the first submission.
 * 2. Read from the completion queue.
 * 3. Release and collect the slower task.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: CompletableFuture.anyOf.
 *
 * Advantages: A slow early submission cannot block consumption of a later result.
 *
 * Disadvantages: The collector must still handle failures and count completions.
 *
 * Common mistakes: Confusing the first completed result with the first successful result.
 *
 * Interview questions: Return the first completed result regardless of submission order.
 * Follow-up: How would you change the collector to skip failures?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] submitted second
 * [main] submitted first
 * </pre>
 * The second submission must be collected before the first gate opens.
 */
public class P07_FirstCompletedTaskResult {
    public static void main(String[] args) throws Exception {
        // Gate the first submission.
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
