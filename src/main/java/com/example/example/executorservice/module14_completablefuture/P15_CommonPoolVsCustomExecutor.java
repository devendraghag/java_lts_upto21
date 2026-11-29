package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Common Pool Vs Custom Executor
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Java 21 normally uses the common ForkJoinPool for default async stages.
 *
 * Why do we need it?
 * Compose independent service responses.
 *
 * How does it work internally?
 * With insufficient common parallelism it falls back to a new thread per task.
 *
 * Step-by-step execution:
 * 1. Run once on the default executor.
 * 2. Run again on a supplied pool.
 * 3. Compare thread names.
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
 * Interview questions: What controls common pool vs custom executor in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [ForkJoinPool.commonPool-worker-1] default async
 * [pool-1-thread-1] explicit pool
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P15_CommonPoolVsCustomExecutor {
    public static void main(String[] args) throws Exception {
        // Run once on the default executor.
        try (var pool = Executors.newFixedThreadPool(2)) {
            CompletableFuture.runAsync(() -> log("default async")).join();
            CompletableFuture.runAsync(() -> log("explicit pool"), pool).join();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
