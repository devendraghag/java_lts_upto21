package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Custom Executor
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Passing a named executor isolates a workload and makes its worker visible in logs.
 *
 * Why do we need it?
 * Compose independent service responses.
 *
 * How does it work internally?
 * Passing a named executor isolates a workload and makes its worker visible in logs.
 *
 * Step-by-step execution:
 * 1. Name a dedicated worker pool.
 * 2. Pass it to runAsync.
 * 3. Check the actual thread.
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
 * Interview questions: What controls custom executor in this program? Which part would you change
 * for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [billing-1] billing call
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P14_CustomExecutorExample {
    public static void main(String[] args) throws Exception {
        // Name a dedicated worker pool.
        try (var pool = Executors.newFixedThreadPool(2, Thread.ofPlatform().name("billing-", 1).factory())) {
            CompletableFuture.runAsync(() -> log("billing call"), pool).join();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
