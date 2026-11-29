package com.example.example.executorservice.module04_tasksubmission;

import java.util.concurrent.*;

/**
 * Topic: Submit Exception Handling
 *
 * Difficulty: Beginner
 *
 * What is it?
 * FutureTask catches the exception.
 *
 * Why do we need it?
 * Surface a worker failure to the service that owns the job.
 *
 * How does it work internally?
 * get reports its cause inside ExecutionException.
 *
 * Step-by-step execution:
 * 1. Throw during a submitted job.
 * 2. Call get.
 * 3. Read the original failure from the wrapper.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> execute / submit -> worker -> task
 * }</pre>
 *
 * Real-world use case: Dispatch a job and observe its outcome.
 *
 * Advantages: The caller can diagnose the original cause.
 *
 * Disadvantages: Unobserved Futures can conceal business failures.
 *
 * Common mistakes: Treating isDone as evidence of success.
 *
 * Interview questions: Why might no stack trace appear when a submitted task fails?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] cause=java.lang.IllegalStateException: payment failed
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P07_SubmitExceptionHandling {
    public static void main(String[] args) throws Exception {
        // Throw during a submitted job.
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
