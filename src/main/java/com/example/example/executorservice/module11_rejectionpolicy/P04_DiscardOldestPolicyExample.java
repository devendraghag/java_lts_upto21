package com.example.example.executorservice.module11_rejectionpolicy;

import java.util.concurrent.*;

/**
 * Topic: Discard Oldest Policy
 *
 * Difficulty: Advanced
 *
 * What is it?
 * DiscardOldestPolicy evicts the queue head and retries the new task.
 *
 * Why do we need it?
 * Diagnose missing work in a best-effort pipeline.
 *
 * How does it work internally?
 * The old queued job disappears.
 *
 * Step-by-step execution:
 * 1. Occupy worker and queue.
 * 2. Submit a replacement.
 * 3. Check which queued job survives.
 *
 * Architecture diagram:
 * <pre>{@code
 * Submitter -> saturated executor -> rejection handler
 * }</pre>
 *
 * Real-world use case: Protect overloaded request handlers.
 *
 * Advantages: A controlled burst exposes exactly which work survives overload.
 *
 * Disadvantages: A discarded FutureTask can leave its caller waiting indefinitely.
 *
 * Common mistakes: Counting a normally returning submit as proof that a job ran.
 *
 * Interview questions: Which waiting task does DiscardOldestPolicy remove?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] submission returned
 * [pool-1-thread-1] new job
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P04_DiscardOldestPolicyExample {
    public static void main(String[] args) throws Exception {
        // Occupy worker and queue.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1), new ThreadPoolExecutor.DiscardOldestPolicy())) {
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
