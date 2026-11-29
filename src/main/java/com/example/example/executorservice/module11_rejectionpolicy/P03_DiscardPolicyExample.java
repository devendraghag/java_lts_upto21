package com.example.example.executorservice.module11_rejectionpolicy;

import java.util.concurrent.*;

/**
 * Topic: Discard Policy
 *
 * Difficulty: Advanced
 *
 * What is it?
 * DiscardPolicy silently drops the incoming task.
 *
 * Why do we need it?
 * Diagnose missing work in a best-effort pipeline.
 *
 * How does it work internally?
 * Its log line never appears.
 *
 * Step-by-step execution:
 * 1. Occupy worker and queue.
 * 2. Submit one more task.
 * 3. Compare accepted-looking return with missing output.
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
 * Interview questions: Which task disappears under DiscardPolicy?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] submission returned
 * [pool-1-thread-1] old queued job
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P03_DiscardPolicyExample {
    public static void main(String[] args) throws Exception {
        // Occupy worker and queue.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1), new ThreadPoolExecutor.DiscardPolicy())) {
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
