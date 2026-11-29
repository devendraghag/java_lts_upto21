package com.example.example.executorservice.module11_rejectionpolicy;

import java.util.concurrent.*;

/**
 * Topic: Abort Policy
 *
 * Difficulty: Advanced
 *
 * What is it?
 * AbortPolicy throws synchronously so the caller can fail the operation or retry under a budget.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * AbortPolicy throws synchronously so the caller can fail the operation or retry under a budget.
 *
 * Step-by-step execution:
 * 1. Saturate the worker and queue.
 * 2. Submit another job.
 * 3. Catch AbortPolicy's rejection.
 *
 * Architecture diagram:
 * <pre>{@code
 * Submitter -> saturated executor -> rejection handler
 * }</pre>
 *
 * Real-world use case: Protect overloaded request handlers.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Interview questions: How does a caller know AbortPolicy rejected a payment?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] caller sees rejection
 * [main] submission returned
 * [pool-1-thread-1] old queued job
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P01_AbortPolicyExample {
    public static void main(String[] args) throws Exception {
        // Saturate the worker and queue.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1), new ThreadPoolExecutor.AbortPolicy())) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            try {
                pool.execute(() -> log("old queued job"));
                try { pool.execute(() -> log("new job")); }
                catch (RejectedExecutionException full) { log("caller sees rejection"); }
                log("submission returned");
            } finally { release.countDown(); }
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
