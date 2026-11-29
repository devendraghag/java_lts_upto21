package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Any Of
 *
 * Difficulty: Advanced
 *
 * What is it?
 * anyOf relays the first completion including failure.
 *
 * Why do we need it?
 * Compose independent service responses.
 *
 * How does it work internally?
 * Other computations continue.
 *
 * Step-by-step execution:
 * 1. Start two competing stages.
 * 2. Await the first completion.
 * 3. Read the winning value.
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
 * Interview questions: Can a failed stage win anyOf?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] west
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P10_AnyOfExample {
    public static void main(String[] args) throws Exception {
        // Start two competing stages.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = CompletableFuture.supplyAsync(() -> io("east"), pool);
            var b = CompletableFuture.supplyAsync(() -> "west", pool);
            log(CompletableFuture.anyOf(a, b).join());
        }
    }

    // Stand-in for a blocking downstream call. No network access is needed.
    private static String io(String result) {
        try {
            Thread.sleep(20);
            return result;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new CancellationException("Call interrupted");
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
