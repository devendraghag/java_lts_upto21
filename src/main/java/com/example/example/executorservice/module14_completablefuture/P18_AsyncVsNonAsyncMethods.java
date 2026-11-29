package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Async Vs Non Async Methods
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Registering a non-async continuation on an already completed stage lets the caller run it.
 *
 * Why do we need it?
 * Compose independent service responses.
 *
 * How does it work internally?
 * The async overload dispatches to its executor.
 *
 * Step-by-step execution:
 * 1. Start with an already completed stage.
 * 2. Register inline and async consumers.
 * 3. Compare execution threads.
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
 * Interview questions: What controls async vs non async methods in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] inline 21
 * [pool-1-thread-1] scheduled 21
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P18_AsyncVsNonAsyncMethods {
    public static void main(String[] args) throws Exception {
        // Start with an already completed stage.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var ready = CompletableFuture.completedFuture(21);
            ready.thenAccept(n -> log("inline " + n)).join();
            ready.thenAcceptAsync(n -> log("scheduled " + n), pool).join();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
