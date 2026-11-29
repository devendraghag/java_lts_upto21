package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Then Combine
 *
 * Difficulty: Advanced
 *
 * What is it?
 * thenCombine runs a function when both independent inputs succeed.
 *
 * Why do we need it?
 * Build a dependent or fan-in service response.
 *
 * How does it work internally?
 * thenCombine runs a function when both independent inputs succeed.
 *
 * Step-by-step execution:
 * 1. Start two calculations.
 * 2. Register a combining function.
 * 3. Read one typed answer.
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
 * Interview questions: How do you merge two independent typed results?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] source
 * [main] 42
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P08_ThenCombineExample {
    public static void main(String[] args) throws Exception {
        // Start two calculations.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var stage = CompletableFuture.supplyAsync(() -> { log("source"); return 21; }, pool)
                    .thenCombine(CompletableFuture.supplyAsync(() -> 2, pool), (a, b) -> a * b);
            log(stage.join());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
