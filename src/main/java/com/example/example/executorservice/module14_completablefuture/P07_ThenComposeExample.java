package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Then Compose
 *
 * Difficulty: Advanced
 *
 * What is it?
 * thenCompose flattens a dependent asynchronous lookup into a single result stage.
 *
 * Why do we need it?
 * Build a dependent or fan-in service response.
 *
 * How does it work internally?
 * thenCompose flattens a dependent asynchronous lookup into a single result stage.
 *
 * Step-by-step execution:
 * 1. Produce the first value.
 * 2. Start a dependent asynchronous calculation.
 * 3. Join the flattened value.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> source stage -> continuation -> outcome
 * }</pre>
 *
 * Real-world use case: Compose independent service responses.
 *
 * Advantages: A continuation becomes runnable when its inputs are available.
 *
 * Disadvantages: A blocking continuation can occupy the thread completing its source.
 *
 * Common mistakes: Assuming every stage automatically uses the source's executor.
 *
 * Interview questions: When should thenCompose replace thenApply?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] source
 * [main] 42
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P07_ThenComposeExample {
    public static void main(String[] args) throws Exception {
        // Produce the first value.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var stage = CompletableFuture.supplyAsync(() -> { log("source"); return 21; }, pool)
                    .thenCompose(n -> CompletableFuture.supplyAsync(() -> n * 2, pool));
            log(stage.join());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
