package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Task Exception Handling Solution
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Reading get exposes the original cause.
 *
 * Why do we need it?
 * Surface a worker failure to the service that owns the job.
 *
 * How does it work internally?
 * Attach a job ID in production and record the failure once.
 *
 * Step-by-step execution:
 * 1. Trigger a task failure.
 * 2. Retrieve the Future.
 * 3. Report its underlying cause.
 *
 * Architecture diagram:
 * <pre>{@code
 * Small workload -> constrained resource -> symptom -> diagnosis
 * }</pre>
 *
 * Real-world use case: Diagnose service stalls using bounded reproductions.
 *
 * Advantages: The caller can diagnose the original cause.
 *
 * Disadvantages: Unobserved Futures can conceal business failures.
 *
 * Common mistakes: Treating isDone as evidence of success. Reading get exposes the original cause.
 * Attach a job ID in production and record the failure once.
 *
 * Track accepted, succeeded and failed jobs separately. Inspect the failed Future's cause.
 * Normal worker liveness and a completed-task counter include exceptional completions. Give
 * each submitted outcome an owner.
 *
 * Interview questions: What controls task exception handling solution in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] cause=java.lang.IllegalStateException: payment failed
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P12_TaskExceptionHandlingSolution {
    public static void main(String[] args) throws Exception {
        // Trigger a task failure.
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
