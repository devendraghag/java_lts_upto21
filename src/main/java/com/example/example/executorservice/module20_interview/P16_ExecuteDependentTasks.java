package com.example.example.executorservice.module20_interview;

import java.util.concurrent.*;

/**
 * Topic: Execute Dependent Tasks
 *
 * Difficulty: Advanced
 *
 * What is it?
 * thenApplyAsync expresses a dependency while leaving the worker free between stages.
 *
 * Why do we need it?
 * Execute a parent operation only after its child produces a value.
 *
 * How does it work internally?
 * thenApplyAsync expresses a dependency while leaving the worker free between stages.
 *
 * Step-by-step execution:
 * 1. Start the child stage.
 * 2. Attach its parent as a dependent action.
 * 3. Join the completed chain.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: join from an external coordinator.
 *
 * Advantages: A continuation becomes runnable when its inputs are available.
 *
 * Disadvantages: A blocking continuation can occupy the thread completing its source.
 *
 * Common mistakes: Assuming every stage automatically uses the source's executor.
 *
 * Interview questions: Execute a parent operation only after its child produces a value.
 * Follow-up: Why can get inside a single-worker parent cause starvation?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] parent received child
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P16_ExecuteDependentTasks {
    public static void main(String[] args) throws Exception {
        // Start the child stage.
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
