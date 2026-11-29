package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Thread Local Cleanup Solution
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A finally block removes request context before returning the worker.
 *
 * Why do we need it?
 * Attach a trace or user ID to request processing.
 *
 * How does it work internally?
 * Reuse then yields a null value for the next request.
 *
 * Step-by-step execution:
 * 1. Remove context inside finally.
 * 2. Reuse the worker.
 * 3. Verify the next request sees no previous value.
 *
 * Architecture diagram:
 * <pre>{@code
 * Small workload -> constrained resource -> symptom -> diagnosis
 * }</pre>
 *
 * Real-world use case: Diagnose service stalls using bounded reproductions.
 *
 * Advantages: Context is directly available to code running on the same thread.
 *
 * Disadvantages: Pooled workers can retain stale values across unrelated tasks.
 *
 * Common mistakes: Failing to clean up a worker's context in finally. A finally block removes
 * request context before returning the worker. Reuse then yields a null value for the next
 * request.
 *
 * Submit two requests with different identities to the same worker. A stale identity on the
 * second request confirms context leakage. Use task-scoped cleanup and inspect large values
 * retained by long-lived ThreadLocal maps.
 *
 * Interview questions: What controls thread local cleanup solution in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] alice
 * [main] next request sees null
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P18_ThreadLocalCleanupSolution {
    public static void main(String[] args) throws Exception {
        // Remove context inside finally.
        try (var pool = Executors.newSingleThreadExecutor()) {
            var context = new ThreadLocal<String>();
            pool.submit(() -> {
                context.set("alice");
                try { log(context.get()); } finally { context.remove(); }
            }).get();
            log("next request sees " + pool.submit(context::get).get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
