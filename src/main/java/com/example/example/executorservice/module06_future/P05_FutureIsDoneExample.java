package com.example.example.executorservice.module06_future;

import java.util.concurrent.*;

/**
 * Topic: Future Is Done
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * isDone becomes true after success, failure or cancellation.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * isDone becomes true after success, failure or cancellation.
 *
 * Step-by-step execution:
 * 1. Check state while gated.
 * 2. Release the producer and get its result.
 * 3. Check terminal state.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> Future -> completion state -> result
 * }</pre>
 *
 * Real-world use case: Coordinate an asynchronous lookup.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Interview questions: Does isDone imply success?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] false
 * [main] true
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P05_FutureIsDoneExample {
    public static void main(String[] args) throws Exception {
        // Check state while gated.
        try (var pool = Executors.newFixedThreadPool(2)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            var task = pool.submit(() -> { await(release); return "ready"; });
            log(task.isDone());
            // Let the blocked task finish so the executor can drain.
            release.countDown();
            task.get();
            log(task.isDone());
        }
    }

    private static void await(CountDownLatch gate) {
        try {
            if (!gate.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Gate timed out");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
