package com.example.example.executorservice.module11_rejectionpolicy;

import java.util.concurrent.*;

/**
 * Topic: Rejection Policy After Shutdown
 *
 * Difficulty: Advanced
 *
 * What is it?
 * CallerRunsPolicy silently drops after shutdown.
 *
 * Why do we need it?
 * Throttle a producer when a bounded work queue fills.
 *
 * How does it work internally?
 * Cancel the known dropped handle so nobody waits indefinitely.
 *
 * Step-by-step execution:
 * 1. Shut down the pool.
 * 2. Submit under CallerRunsPolicy.
 * 3. Inspect and cancel the dropped handle.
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
 * Interview questions: Does CallerRunsPolicy still execute after shutdown?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] completed=false
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P08_RejectionPolicyAfterShutdown {
    public static void main(String[] args) throws Exception {
        // Shut down the pool.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1), new ThreadPoolExecutor.CallerRunsPolicy())) {
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            var lost = pool.submit(() -> log("late"));
            log("completed=" + lost.isDone());
            lost.cancel(false);
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
