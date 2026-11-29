package com.example.example.executorservice.module04_tasksubmission;

import java.util.concurrent.*;

/**
 * Topic: Execute Exception Handling
 *
 * Difficulty: Beginner
 *
 * What is it?
 * An unchecked exception escaping execute can kill its worker.
 *
 * Why do we need it?
 * Dispatch a job and observe its outcome.
 *
 * How does it work internally?
 * The pool replaces the worker if work remains.
 *
 * Step-by-step execution:
 * 1. Install a worker error handler.
 * 2. Dispatch a throwing action.
 * 3. Observe the next job on a replacement.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> execute / submit -> worker -> task
 * }</pre>
 *
 * Real-world use case: Dispatch a job and observe its outcome.
 *
 * Advantages: A Future transfers results and failures to the caller.
 *
 * Disadvantages: Result tracking adds allocation and observation costs.
 *
 * Common mistakes: Ignoring submitted Futures hides failures.
 *
 * Interview questions: Can a failed execute task kill a worker?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [jobs-1] jobs-1 failed: broken job
 * [jobs-2] next job
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P06_ExecuteExceptionHandling {
    public static void main(String[] args) throws Exception {
        // Install a worker error handler.
        try (var pool = Executors.newSingleThreadExecutor(Thread.ofPlatform().name("jobs-", 1).uncaughtExceptionHandler((thread, error) -> log(thread.getName() + " failed: " + error.getMessage())).factory())) {
            pool.execute(() -> { throw new IllegalStateException("broken job"); });
            pool.execute(() -> log("next job"));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
