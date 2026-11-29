package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Then Run
 *
 * Difficulty: Advanced
 *
 * What is it?
 * thenRun triggers an action after success without passing the previous value.
 *
 * Why do we need it?
 * Compose independent service responses.
 *
 * How does it work internally?
 * thenRun triggers an action after success without passing the previous value.
 *
 * Step-by-step execution:
 * 1. Compute the source.
 * 2. Attach a success action.
 * 3. Observe completion after the action.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> source stage -> continuation -> outcome
 * }</pre>
 *
 * Real-world use case: Compose independent service responses.
 *
 * Advantages: Stages express dependencies without manual polling.
 *
 * Disadvantages: Implicit execution contexts can cause interference.
 *
 * Common mistakes: Blocking common-pool workers on slow I/O.
 *
 * Interview questions: What controls then run in this program? Which part would you change for a
 * larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] source
 * [pool-1-thread-1] success signal
 * [main] null
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P06_ThenRunExample {
    public static void main(String[] args) throws Exception {
        // Compute the source.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var stage = CompletableFuture.supplyAsync(() -> { log("source"); return 21; }, pool)
                    .thenRun(() -> log("success signal"));
            log(stage.join());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
