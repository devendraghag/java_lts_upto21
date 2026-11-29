package com.example.example.executorservice.module06_future;

import java.util.concurrent.*;

/**
 * Topic: Future Non Blocking Check
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * isDone reads completion state immediately, allowing the caller to continue other work.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * isDone reads completion state immediately, allowing the caller to continue other work.
 *
 * Step-by-step execution:
 * 1. Hold the result behind a latch.
 * 2. Check readiness and continue on main.
 * 3. Release the task and read the result.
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
 * Interview questions: How can a caller check progress without blocking?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] ready now=false
 * [main] caller can do other work
 * [main] ready
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P04_FutureNonBlockingCheck {
    public static void main(String[] args) throws Exception {
        // Hold the result behind a latch.
        try (var pool = Executors.newFixedThreadPool(2)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            var task = pool.submit(() -> { await(release); return "ready"; });
            log("ready now=" + task.isDone());
            log("caller can do other work");
            // Let the blocked task finish so the executor can drain.
            release.countDown();
            log(task.get());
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
