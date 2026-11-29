package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Parallel Microservice Calls
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Submit independent reads before waiting for either.
 *
 * Why do we need it?
 * Build a dependent or fan-in service response.
 *
 * How does it work internally?
 * thenCombine assembles their responses.
 *
 * Step-by-step execution:
 * 1. Submit product and price lookups.
 * 2. Combine both results.
 * 3. Read the aggregate.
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
 * Interview questions: What controls parallel microservice calls in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] book costs 25
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P19_ParallelMicroserviceCalls {
    public static void main(String[] args) throws Exception {
        // Submit product and price lookups.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var product = CompletableFuture.supplyAsync(() -> io("book"), pool);
            var price = CompletableFuture.supplyAsync(() -> io("25"), pool);
            log(product.thenCombine(price, (name, cost) -> name + " costs " + cost).join());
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
