package com.example.example.executorservice.module18_realtime;

import java.util.concurrent.*;

/**
 * Topic: Thread Pool Overload Protection
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Reject excess traffic at admission and translate rejection into a retryable overload response.
 *
 * Why do we need it?
 * Fill a bounded request executor.
 *
 * How does it work internally?
 * Reject excess traffic at admission and translate rejection into a retryable overload response.
 *
 * Step-by-step execution:
 * 1. Fill a bounded request executor.
 * 2. Submit excess work.
 * 3. Handle overload on the caller.
 *
 * Architecture diagram:
 * <pre>{@code
 * Requests -> worker + bounded queue -> rejection -> caller
 * }</pre>
 *
 * Real-world use case: Process service requests with explicit resource limits.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Admission failure occurs before a new job starts. Return an explicit overload result and cap
 * retry attempts. A larger queue can hide overload until caller deadlines expire.
 *
 * Interview questions: What controls thread pool overload protection in this program? Which part
 * would you change for a larger workload?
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
public class P16_ThreadPoolOverloadProtection {
    public static void main(String[] args) throws Exception {
        // Fill a bounded request executor.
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
