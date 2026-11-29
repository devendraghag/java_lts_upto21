package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Thread Local Data Leak Problem
 *
 * Difficulty: Advanced
 *
 * What is it?
 * The same single worker retains Alice across requests.
 *
 * Why do we need it?
 * Attach a trace or user ID to request processing.
 *
 * How does it work internally?
 * A different user seeing that value is evidence of missing cleanup.
 *
 * Step-by-step execution:
 * 1. Leave a context value on one worker.
 * 2. Read it from the next request.
 * 3. Remove it during demonstration cleanup.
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
 * Common mistakes: Failing to clean up a worker's context in finally. The same single worker
 * retains Alice across requests. A different user seeing that value is evidence of missing
 * cleanup.
 *
 * Submit two requests with different identities to the same worker. A stale identity on the
 * second request confirms context leakage. Use task-scoped cleanup and inspect large values
 * retained by long-lived ThreadLocal maps.
 *
 * Interview questions: What controls thread local data leak problem in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] next request inherited alice
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P17_ThreadLocalDataLeakProblem {
    public static void main(String[] args) throws Exception {
        // Leave a context value on one worker.
        try (var pool = Executors.newSingleThreadExecutor()) {
            var user = new ThreadLocal<String>();
            pool.submit(() -> user.set("alice")).get();
            try { log("next request inherited " + pool.submit(user::get).get()); }
            finally { pool.submit(user::remove).get(); }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
