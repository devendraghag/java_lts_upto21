package com.example.example.executorservice.module11_rejectionpolicy;

import java.util.concurrent.*;

/**
 * Topic: Thread Pool Backpressure
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Running a job inline occupies the producer, slowing further submissions.
 *
 * Why do we need it?
 * Throttle a producer when a bounded work queue fills.
 *
 * How does it work internally?
 * Avoid holding locks needed by that job.
 *
 * Step-by-step execution:
 * 1. Saturate the executor.
 * 2. Let the producer run excess work.
 * 3. Observe submission return after that work.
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
 * Interview questions: What controls thread pool backpressure in this program? Which part would
 * you change for a larger workload?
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
public class P07_ThreadPoolBackpressure {
    public static void main(String[] args) throws Exception {
        // Saturate the executor.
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
