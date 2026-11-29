package com.example.example.executorservice.module06_future;

import java.util.concurrent.*;

/**
 * Topic: Future Limitations
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Plain Future requires manual coordination to transform results.
 *
 * Why do we need it?
 * Build a dependent or fan-in service response.
 *
 * How does it work internally?
 * CompletableFuture registers dependent actions.
 *
 * Step-by-step execution:
 * 1. Transform a plain Future result on main.
 * 2. Register a transformation on a stage.
 * 3. Compare the two answers.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> Future -> completion state -> result
 * }</pre>
 *
 * Real-world use case: Coordinate an asynchronous lookup.
 *
 * Advantages: A continuation becomes runnable when its inputs are available.
 *
 * Disadvantages: A blocking continuation can occupy the thread completing its source.
 *
 * Common mistakes: Assuming every stage automatically uses the source's executor.
 *
 * Interview questions: What controls future limitations in this program? Which assumption about
 * execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 42
 * [main] 42
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P15_FutureLimitations {
    public static void main(String[] args) throws Exception {
        // Transform a plain Future result on main.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var plain = pool.submit(() -> 21);
            log(plain.get() * 2);
            var staged = CompletableFuture.supplyAsync(() -> 21, pool).thenApply(n -> n * 2);
            log(staged.join());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
