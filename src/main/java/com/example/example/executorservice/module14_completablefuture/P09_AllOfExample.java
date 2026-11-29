package com.example.example.executorservice.module14_completablefuture;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: All Of
 *
 * Difficulty: Advanced
 *
 * What is it?
 * allOf is a completion barrier with a Void result.
 *
 * Why do we need it?
 * Compose independent service responses.
 *
 * How does it work internally?
 * Read the individual values after success.
 *
 * Step-by-step execution:
 * 1. Start both lookups.
 * 2. Join the group barrier.
 * 3. Read the two original values.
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
 * Interview questions: What controls all of in this program? Which part would you change for a
 * larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] [east, west]
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P09_AllOfExample {
    public static void main(String[] args) throws Exception {
        // Start both lookups.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = CompletableFuture.supplyAsync(() -> io("east"), pool);
            var b = CompletableFuture.supplyAsync(() -> "west", pool);
            CompletableFuture.allOf(a, b).join();
            log(List.of(a.join(), b.join()));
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
