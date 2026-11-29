package com.example.example.executorservice.module06_future;

import java.util.concurrent.*;

/**
 * Topic: Future Get
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Repeated get calls return the stored result.
 *
 * Why do we need it?
 * Coordinate an asynchronous lookup.
 *
 * How does it work internally?
 * The computation runs once.
 *
 * Step-by-step execution:
 * 1. Submit one value.
 * 2. Read with a timeout.
 * 3. Read the cached result again.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> Future -> completion state -> result
 * }</pre>
 *
 * Real-world use case: Coordinate an asynchronous lookup.
 *
 * Advantages: The caller controls when to wait.
 *
 * Disadvantages: Waiting occupies the caller and can delay other work.
 *
 * Common mistakes: Assuming a timeout stops the computation.
 *
 * Interview questions: Does calling get twice repeat the computation?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 42
 * [main] 42
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P02_FutureGetExample {
    public static void main(String[] args) throws Exception {
        // Submit one value.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var answer = pool.submit(() -> 21 * 2);
            log(answer.get(5, TimeUnit.SECONDS));
            log(answer.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
