package com.example.example.executorservice.module11_rejectionpolicy;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: All Rejection Policies Comparison
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Compare which job runs and where.
 *
 * Why do we need it?
 * Throttle a producer when a bounded work queue fills.
 *
 * How does it work internally?
 * Critical operations need an explicit failure or durable admission and recovery.
 *
 * Step-by-step execution:
 * 1. Install each policy in turn.
 * 2. Repeat the same gated burst.
 * 3. Compare caller behavior and surviving tasks.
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
 * Interview questions: What controls all rejection policies comparison in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run (excerpt):
 * <pre>
 * [main] AbortPolicy
 * [main] caller sees rejection
 * [main] submission returned
 * [pool-1-thread-1] old queued job
 * ... (intermediate lines omitted) ...
 * [main] submission returned
 * [pool-3-thread-1] old queued job
 * [main] DiscardOldestPolicy
 * [main] submission returned
 * [pool-4-thread-1] new job
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P10_AllRejectionPoliciesComparison {
    public static void main(String[] args) throws Exception {
        // Install each policy in turn.
        for (var policy : List.of(new ThreadPoolExecutor.AbortPolicy(), new ThreadPoolExecutor.CallerRunsPolicy(),
                new ThreadPoolExecutor.DiscardPolicy(), new ThreadPoolExecutor.DiscardOldestPolicy())) {
            log(policy.getClass().getSimpleName());
            try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                    new ArrayBlockingQueue<>(1), policy)) {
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
