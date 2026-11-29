package com.example.example.executorservice.module08_lifecycle;

import java.util.concurrent.*;

/**
 * Topic: Submit Task After Shutdown
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * The default AbortPolicy reports a late submission synchronously to its caller.
 *
 * Why do we need it?
 * Surface a worker failure to the service that owns the job.
 *
 * How does it work internally?
 * The default AbortPolicy reports a late submission synchronously to its caller.
 *
 * Step-by-step execution:
 * 1. Close admission.
 * 2. Attempt a late submission.
 * 3. Catch rejection on the submitting thread.
 *
 * Architecture diagram:
 * <pre>{@code
 * Owner -> shutdown -> worker exit -> termination
 * }</pre>
 *
 * Real-world use case: Drain accepted jobs during application shutdown.
 *
 * Advantages: The caller can diagnose the original cause.
 *
 * Disadvantages: Unobserved Futures can conceal business failures.
 *
 * Common mistakes: Treating isDone as evidence of success.
 *
 * Interview questions: What controls submit task after shutdown in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] late task rejected
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P10_SubmitTaskAfterShutdown {
    public static void main(String[] args) throws Exception {
        // Close admission.
        try (var pool = Executors.newFixedThreadPool(2)) {
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            try { pool.submit(() -> log("late")); }
            catch (RejectedExecutionException closed) { log("late task rejected"); }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
