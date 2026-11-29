package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Handle
 *
 * Difficulty: Advanced
 *
 * What is it?
 * handle can transform both successful values and failures into a new outcome.
 *
 * Why do we need it?
 * Compose independent service responses.
 *
 * How does it work internally?
 * handle can transform both successful values and failures into a new outcome.
 *
 * Step-by-step execution:
 * 1. Fail a calculation.
 * 2. Inspect both value and error in handle.
 * 3. Return a degraded answer.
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
 * Interview questions: What controls handle in this program? Which part would you change for a
 * larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] degraded
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P12_HandleExample {
    public static void main(String[] args) throws Exception {
        // Fail a calculation.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var failed = CompletableFuture.<String>supplyAsync(() -> { throw new IllegalStateException("offline"); }, pool);
            log(failed.handle((value, error) -> error == null ? value : "degraded").join());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
