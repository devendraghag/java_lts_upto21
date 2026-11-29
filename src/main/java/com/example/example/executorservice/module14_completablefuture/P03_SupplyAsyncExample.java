package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Supply Async
 *
 * Difficulty: Advanced
 *
 * What is it?
 * supplyAsync schedules a Supplier on the chosen executor and records its value.
 *
 * Why do we need it?
 * Compose independent service responses.
 *
 * How does it work internally?
 * supplyAsync schedules a Supplier on the chosen executor and records its value.
 *
 * Step-by-step execution:
 * 1. Supply a value on a worker.
 * 2. Observe the source thread.
 * 3. Join the typed result.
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
 * Interview questions: What controls supply async in this program? Which part would you change for
 * a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] source
 * [main] 21
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P03_SupplyAsyncExample {
    public static void main(String[] args) throws Exception {
        // Supply a value on a worker.
        try (var pool = Executors.newFixedThreadPool(2)) {
            log(CompletableFuture.supplyAsync(() -> { log("source"); return 21; }, pool).join());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
