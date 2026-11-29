package com.example.example.executorservice.module04_tasksubmission;

import java.util.concurrent.*;

/**
 * Topic: Uncaught Exception Handler
 *
 * Difficulty: Beginner
 *
 * What is it?
 * A per-thread handler receives an escaping task exception on the dying thread.
 *
 * Why do we need it?
 * Dispatch a job and observe its outcome.
 *
 * How does it work internally?
 * Submitted task exceptions normally stay in the Future.
 *
 * Step-by-step execution:
 * 1. Create threads with an error handler.
 * 2. Execute a failing action.
 * 3. Inspect the worker and error message.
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
 * Interview questions: What controls uncaught exception handler in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [jobs-1] jobs-1 failed: invalid total
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P08_UncaughtExceptionHandlerExample {
    public static void main(String[] args) throws Exception {
        // Create threads with an error handler.
        try (var pool = Executors.newSingleThreadExecutor(Thread.ofPlatform().name("jobs-", 1).uncaughtExceptionHandler((thread, error) -> log(thread.getName() + " failed: " + error.getMessage())).factory())) {
            pool.execute(() -> { throw new ArithmeticException("invalid total"); });
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
