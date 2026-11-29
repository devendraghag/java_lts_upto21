package com.example.example.executorservice.module16_virtualthreads;

import java.util.concurrent.*;

/**
 * Topic: Virtual Thread Exception Handling
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A Future from a virtual-thread executor records exceptions in the same way as other submitted
 * tasks.
 *
 * Why do we need it?
 * Surface a worker failure to the service that owns the job.
 *
 * How does it work internally?
 * A Future from a virtual-thread executor records exceptions in the same way as other submitted
 * tasks.
 *
 * Step-by-step execution:
 * 1. Fail a virtual-thread task.
 * 2. Call get.
 * 3. Inspect the exception cause.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task -> virtual thread -> JVM scheduler -> carrier
 * }</pre>
 *
 * Real-world use case: Handle many concurrent blocking requests.
 *
 * Advantages: The caller can diagnose the original cause.
 *
 * Disadvantages: Unobserved Futures can conceal business failures.
 *
 * Common mistakes: Treating isDone as evidence of success.
 *
 * Interview questions: What controls virtual thread exception handling in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] cause=java.lang.IllegalStateException: payment failed
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P16_VirtualThreadExceptionHandling {
    public static void main(String[] args) throws Exception {
        // Fail a virtual-thread task.
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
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
