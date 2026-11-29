package com.example.example.executorservice.module11_rejectionpolicy;

import java.util.concurrent.*;

/**
 * Topic: Caller Runs Policy
 *
 * Difficulty: Advanced
 *
 * What is it?
 * CallerRunsPolicy executes excess work on the submitting thread while the executor is open.
 *
 * Why do we need it?
 * Throttle a producer when a bounded work queue fills.
 *
 * How does it work internally?
 * CallerRunsPolicy executes excess work on the submitting thread while the executor is open.
 *
 * Step-by-step execution:
 * 1. Fill all executor capacity.
 * 2. Submit another job.
 * 3. Inspect which thread runs it.
 *
 * Architecture diagram:
 * <pre>{@code
 * Submitter -> saturated executor -> rejection handler
 * }</pre>
 *
 * Real-world use case: Protect overloaded request handlers.
 *
 * Advantages: Inline execution feeds downstream latency back to the producer.
 *
 * Disadvantages: The caller can hold a lock or belong to a latency-sensitive event loop.
 *
 * Common mistakes: Assuming the policy also runs rejected tasks after shutdown.
 *
 * Interview questions: Why does CallerRunsPolicy slow a producer?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] new job
 * [main] submission returned
 * [pool-1-thread-1] old queued job
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P02_CallerRunsPolicyExample {
    public static void main(String[] args) throws Exception {
        // Fill all executor capacity.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1), new ThreadPoolExecutor.CallerRunsPolicy())) {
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
