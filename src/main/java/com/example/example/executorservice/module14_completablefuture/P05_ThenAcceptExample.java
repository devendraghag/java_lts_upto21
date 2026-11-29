package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Then Accept
 *
 * Difficulty: Advanced
 *
 * What is it?
 * thenAccept consumes a successful value and yields a Void stage.
 *
 * Why do we need it?
 * Compose independent service responses.
 *
 * How does it work internally?
 * thenAccept consumes a successful value and yields a Void stage.
 *
 * Step-by-step execution:
 * 1. Compute the source.
 * 2. Consume its value in a callback.
 * 3. Observe Void completion.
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
 * Interview questions: What controls then accept in this program? Which part would you change for
 * a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] source
 * [pool-1-thread-1] consume 21
 * [main] null
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P05_ThenAcceptExample {
    public static void main(String[] args) throws Exception {
        // Compute the source.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var stage = CompletableFuture.supplyAsync(() -> { log("source"); return 21; }, pool)
                    .thenAccept(n -> log("consume " + n));
            log(stage.join());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
