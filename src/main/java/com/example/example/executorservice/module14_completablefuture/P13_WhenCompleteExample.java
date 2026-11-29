package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: When Complete
 *
 * Difficulty: Advanced
 *
 * What is it?
 * whenComplete observes the outcome.
 *
 * Why do we need it?
 * Compose independent service responses.
 *
 * How does it work internally?
 * A normally returning observer preserves the original failure.
 *
 * Step-by-step execution:
 * 1. Fail a stage.
 * 2. Log its outcome in an observer.
 * 3. Catch the propagated exception.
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
 * Interview questions: Does whenComplete normally recover a failed result?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] observed java.util.concurrent.CompletionException: java.lang.IllegalStateException: offline
 * [main] failure propagated
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P13_WhenCompleteExample {
    public static void main(String[] args) throws Exception {
        // Fail a stage.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var failed = CompletableFuture.<String>supplyAsync(() -> { throw new IllegalStateException("offline"); }, pool);
            try { failed.whenComplete((value, error) -> log("observed " + error)).join(); }
            catch (CompletionException expected) { log("failure propagated"); }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
