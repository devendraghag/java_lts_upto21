package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Run Async
 *
 * Difficulty: Advanced
 *
 * What is it?
 * runAsync schedules a Runnable and returns CompletableFuture<Void>.
 *
 * Why do we need it?
 * Compose independent service responses.
 *
 * How does it work internally?
 * runAsync schedules a Runnable and returns CompletableFuture<Void>.
 *
 * Step-by-step execution:
 * 1. Schedule a Runnable on the chosen pool.
 * 2. Log its side effect.
 * 3. Join the Void stage.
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
 * Interview questions: What controls run async in this program? Which part would you change for a
 * larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] side effect
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P02_RunAsyncExample {
    public static void main(String[] args) throws Exception {
        // Schedule a Runnable on the chosen pool.
        try (var pool = Executors.newFixedThreadPool(2)) {
            CompletableFuture.runAsync(() -> log("side effect"), pool).join();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
