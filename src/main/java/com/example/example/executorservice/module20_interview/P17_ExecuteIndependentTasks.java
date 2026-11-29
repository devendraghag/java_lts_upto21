package com.example.example.executorservice.module20_interview;

import java.util.concurrent.*;

/**
 * Topic: Execute Independent Tasks
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Independent sources both start before the combination stage needs their values.
 *
 * Why do we need it?
 * Start two independent operations and combine their results.
 *
 * How does it work internally?
 * Independent sources both start before the combination stage needs their values.
 *
 * Step-by-step execution:
 * 1. Start both independent sources.
 * 2. Combine their values.
 * 3. Wait for the aggregate.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: submit Callables and collect Futures.
 *
 * Advantages: A continuation becomes runnable when its inputs are available.
 *
 * Disadvantages: A blocking continuation can occupy the thread completing its source.
 *
 * Common mistakes: Assuming every stage automatically uses the source's executor.
 *
 * Interview questions: Start two independent operations and combine their results. Follow-up:
 * Where should the overall deadline be applied?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] book costs 25
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P17_ExecuteIndependentTasks {
    public static void main(String[] args) throws Exception {
        // Start both independent sources.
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
