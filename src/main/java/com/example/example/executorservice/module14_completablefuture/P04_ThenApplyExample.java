package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Then Apply
 *
 * Difficulty: Advanced
 *
 * What is it?
 * thenApply maps a value synchronously.
 *
 * Why do we need it?
 * Build a dependent or fan-in service response.
 *
 * How does it work internally?
 * The thread completing the source or a caller registering after completion can run it.
 *
 * Step-by-step execution:
 * 1. Compute the source.
 * 2. Register a value transformation.
 * 3. Join its result.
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
 * Interview questions: Which thread can execute a non-async continuation?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] source
 * [pool-1-thread-1] transform
 * [main] 42
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P04_ThenApplyExample {
    public static void main(String[] args) throws Exception {
        // Compute the source.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var stage = CompletableFuture.supplyAsync(() -> { log("source"); return 21; }, pool)
                    .thenApply(n -> { log("transform"); return n * 2; });
            log(stage.join());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
