package com.example.example.executorservice.module06_future;

import java.util.concurrent.*;

/**
 * Topic: Future Execution Exception
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * ExecutionException distinguishes a task failure from interruption of the caller.
 *
 * Why do we need it?
 * Surface a worker failure to the service that owns the job.
 *
 * How does it work internally?
 * ExecutionException distinguishes a task failure from interruption of the caller.
 *
 * Step-by-step execution:
 * 1. Run a failing Callable.
 * 2. Call get.
 * 3. Inspect the ExecutionException cause.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> Future -> completion state -> result
 * }</pre>
 *
 * Real-world use case: Coordinate an asynchronous lookup.
 *
 * Advantages: The caller can diagnose the original cause.
 *
 * Disadvantages: Unobserved Futures can conceal business failures.
 *
 * Common mistakes: Treating isDone as evidence of success.
 *
 * Interview questions: What controls future execution exception in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] cause=java.lang.IllegalStateException: payment failed
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P10_FutureExecutionException {
    public static void main(String[] args) throws Exception {
        // Run a failing Callable.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var result = pool.submit(() -> { throw new IllegalStateException("payment failed"); });
            try {
                result.get();
            } catch (ExecutionException failed) {
                log("cause=" + failed.getCause());
            }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
