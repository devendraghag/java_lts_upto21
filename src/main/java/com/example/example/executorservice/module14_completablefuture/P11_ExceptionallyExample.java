package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Exceptionally
 *
 * Difficulty: Advanced
 *
 * What is it?
 * exceptionally maps a failure to a fallback value while passing successful values through.
 *
 * Why do we need it?
 * Compose independent service responses.
 *
 * How does it work internally?
 * exceptionally maps a failure to a fallback value while passing successful values through.
 *
 * Step-by-step execution:
 * 1. Fail the source stage.
 * 2. Map the error to a fallback.
 * 3. Read the recovered value.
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
 * Interview questions: What controls exceptionally in this program? Which part would you change
 * for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] cached
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P11_ExceptionallyExample {
    public static void main(String[] args) throws Exception {
        // Fail the source stage.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var failed = CompletableFuture.<String>supplyAsync(() -> { throw new IllegalStateException("offline"); }, pool);
            log(failed.exceptionally(error -> "cached").join());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
