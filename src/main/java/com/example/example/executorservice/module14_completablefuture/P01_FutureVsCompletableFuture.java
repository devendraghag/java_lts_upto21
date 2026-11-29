package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Future Vs Completable Future
 *
 * Difficulty: Advanced
 *
 * What is it?
 * get exposes checked interruption and execution errors.
 *
 * Why do we need it?
 * Build a dependent or fan-in service response.
 *
 * How does it work internally?
 * join reports exceptional completion through unchecked CompletionException.
 *
 * Step-by-step execution:
 * 1. Read a plain Future.
 * 2. Attach a transformation to a completion stage.
 * 3. Compare the caller's role.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> source stage -> continuation -> outcome
 * }</pre>
 *
 * Real-world use case: Compose independent service responses.
 *
 * Advantages: A continuation becomes runnable when its inputs are available.
 *
 * Disadvantages: A blocking continuation can occupy the thread completing its source.
 *
 * Common mistakes: Assuming every stage automatically uses the source's executor.
 *
 * Interview questions: What controls future vs completable future in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 21
 * [pool-1-thread-2] source
 * [main] 42
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P01_FutureVsCompletableFuture {
    public static void main(String[] args) throws Exception {
        // Read a plain Future.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var plain = pool.submit(() -> 21);
            log(plain.get());
            log(CompletableFuture.supplyAsync(() -> { log("source"); return 21; }, pool).thenApply(n -> n * 2).join());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
