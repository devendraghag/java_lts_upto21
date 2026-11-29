package com.example.example.executorservice.module04_tasksubmission;

import java.util.concurrent.*;

/**
 * Topic: Future Task Internal
 *
 * Difficulty: Beginner
 *
 * What is it?
 * FutureTask is both Runnable and Future.
 *
 * Why do we need it?
 * Track work submitted through an execute-only boundary.
 *
 * How does it work internally?
 * run invokes the callable and records success or failure.
 *
 * Step-by-step execution:
 * 1. Wrap the calculation yourself.
 * 2. Send the wrapper to execute.
 * 3. Read its result.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> execute / submit -> worker -> task
 * }</pre>
 *
 * Real-world use case: Dispatch a job and observe its outcome.
 *
 * Advantages: One wrapper supplies Runnable execution and Future result access.
 *
 * Disadvantages: Retaining handles unnecessarily keeps outcomes reachable.
 *
 * Common mistakes: Wrapping the wrapper in a second submit and inspecting the wrong Future.
 *
 * Interview questions: Why can a FutureTask be passed to execute?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] stored value
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P09_FutureTaskInternalExample {
    public static void main(String[] args) throws Exception {
        // Wrap the calculation yourself.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var receipt = new FutureTask<>(() -> "stored value");
            pool.execute(receipt);
            log(receipt.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
