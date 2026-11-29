package com.example.example.executorservice.module18_realtime;

import java.util.concurrent.*;

/**
 * Topic: Multiple Executor Bulkhead Pattern
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Separate worker budgets isolate slow background calls from latency-sensitive work.
 *
 * Why do we need it?
 * Occupy the background executor.
 *
 * How does it work internally?
 * Shared downstream dependencies may still bottleneck.
 *
 * Step-by-step execution:
 * 1. Occupy the background executor.
 * 2. Issue a query on the critical pool.
 * 3. Release the background gate after receiving the answer.
 *
 * Architecture diagram:
 * <pre>{@code
 * Background -> slow pool -> blocked lookup
 * Critical   -> fast pool -> independent reply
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
 * Separate executors reserve independent worker capacity. Apply deadlines to both workloads.
 * Shared clients and connection pools may still couple their failure modes.
 *
 * Interview questions: How do separate pools protect a critical request path?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] critical reply
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P13_MultipleExecutorBulkheadPattern {
    public static void main(String[] args) throws Exception {
        // Occupy the background executor.
        try (var slow = Executors.newSingleThreadExecutor();
             var fast = Executors.newSingleThreadExecutor()) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            slow.execute(() -> await(release));
            try { log(fast.submit(() -> "critical reply").get(2, TimeUnit.SECONDS)); }
            finally { release.countDown(); }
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
