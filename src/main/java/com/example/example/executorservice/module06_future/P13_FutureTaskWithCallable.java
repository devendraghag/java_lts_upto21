package com.example.example.executorservice.module06_future;

import java.util.concurrent.*;

/**
 * Topic: Future Task With Callable
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * FutureTask runs its callable at most once even if multiple threads invoke run.
 *
 * Why do we need it?
 * Track work submitted through an execute-only boundary.
 *
 * How does it work internally?
 * FutureTask runs its callable at most once even if multiple threads invoke run.
 *
 * Step-by-step execution:
 * 1. Construct one wrapper.
 * 2. Dispatch that same wrapper twice.
 * 3. Read its single stored result.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> Future -> completion state -> result
 * }</pre>
 *
 * Real-world use case: Coordinate an asynchronous lookup.
 *
 * Advantages: One wrapper supplies Runnable execution and Future result access.
 *
 * Disadvantages: Retaining handles unnecessarily keeps outcomes reachable.
 *
 * Common mistakes: Wrapping the wrapper in a second submit and inspecting the wrong Future.
 *
 * Interview questions: What controls future task with callable in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 42
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P13_FutureTaskWithCallable {
    public static void main(String[] args) throws Exception {
        // Construct one wrapper.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var wrapper = new FutureTask<>(() -> 42);
            pool.execute(wrapper);
            pool.execute(wrapper);
            log(wrapper.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
