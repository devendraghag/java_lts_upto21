package com.example.example.executorservice.module13_threadsafety;

import java.util.concurrent.*;

/**
 * Topic: Thread Pool Starvation Solution
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Schedule the parent continuation after the child finishes.
 *
 * Why do we need it?
 * Build a dependent or fan-in service response.
 *
 * How does it work internally?
 * The worker never waits for work queued behind itself.
 *
 * Step-by-step execution:
 * 1. Submit the child calculation.
 * 2. Attach a dependent continuation.
 * 3. Collect the parent's answer.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task A / Task B -> shared state -> observation
 * }</pre>
 *
 * Real-world use case: Protect shared application state under load.
 *
 * Advantages: A continuation becomes runnable when its inputs are available.
 *
 * Disadvantages: A blocking continuation can occupy the thread completing its source.
 *
 * Common mistakes: Assuming every stage automatically uses the source's executor.
 *
 * Interview questions: What controls thread pool starvation solution in this program? Which
 * assumption about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] parent received child
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P12_ThreadPoolStarvationSolution {
    public static void main(String[] args) throws Exception {
        // Submit the child calculation.
        try (var pool = Executors.newSingleThreadExecutor()) {
            var child = CompletableFuture.supplyAsync(() -> "child", pool);
            var parent = child.thenApplyAsync(value -> "parent received " + value, pool);
            log(parent.join());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
