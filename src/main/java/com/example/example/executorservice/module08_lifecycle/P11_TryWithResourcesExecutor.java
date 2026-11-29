package com.example.example.executorservice.module08_lifecycle;

import java.util.concurrent.*;

/**
 * Topic: Try With Resources Executor
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Java 21 ExecutorService is AutoCloseable.
 *
 * Why do we need it?
 * Drain accepted jobs during application shutdown.
 *
 * How does it work internally?
 * close initiates orderly shutdown and waits for termination.
 *
 * Step-by-step execution:
 * 1. Submit inside a resource scope.
 * 2. Let close wait for the task.
 * 3. Log after leaving the scope.
 *
 * Architecture diagram:
 * <pre>{@code
 * Owner -> shutdown -> worker exit -> termination
 * }</pre>
 *
 * Real-world use case: Drain accepted jobs during application shutdown.
 *
 * Advantages: Explicit ownership permits orderly cleanup.
 *
 * Disadvantages: Slow or uncooperative jobs can delay shutdown.
 *
 * Common mistakes: Assuming shutdown waits for termination.
 *
 * Interview questions: What happens when execution leaves an executor resource block?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] task exits
 * [main] scope closed
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P11_TryWithResourcesExecutor {
    public static void main(String[] args) throws Exception {
        // Submit inside a resource scope.
        try (var pool = Executors.newSingleThreadExecutor()) {
            pool.execute(() -> log("task exits"));
        }
        log("scope closed");
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
