package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Thread Pool Starvation Solution
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A continuation models the dependency without tying up the sole worker.
 *
 * Why do we need it?
 * Build a dependent or fan-in service response.
 *
 * How does it work internally?
 * A continuation models the dependency without tying up the sole worker.
 *
 * Step-by-step execution:
 * 1. Schedule the child first.
 * 2. Queue a continuation only when ready.
 * 3. Read the completed dependency.
 *
 * Architecture diagram:
 * <pre>{@code
 * Small workload -> constrained resource -> symptom -> diagnosis
 * }</pre>
 *
 * Real-world use case: Diagnose service stalls using bounded reproductions.
 *
 * Advantages: A continuation becomes runnable when its inputs are available.
 *
 * Disadvantages: A blocking continuation can occupy the thread completing its source.
 *
 * Common mistakes: Assuming every stage automatically uses the source's executor. A continuation
 * models the dependency without tying up the sole worker.
 *
 * Compare every worker stack with the queued child jobs. Low CPU plus workers waiting on
 * Futures and runnable children in the same queue indicates a dependency cycle. Schedule
 * continuations after their prerequisites.
 *
 * Interview questions: What controls thread pool starvation solution in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] parent received child
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P10_ThreadPoolStarvationSolution {
    public static void main(String[] args) throws Exception {
        // Schedule the child first.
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
