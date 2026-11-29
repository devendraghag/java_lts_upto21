package com.example.example.executorservice.module08_lifecycle;

import java.util.concurrent.*;

/**
 * Topic: Shutdown With Queued Tasks
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Queued tasks accepted before orderly shutdown still execute.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * Queued tasks accepted before orderly shutdown still execute.
 *
 * Step-by-step execution:
 * 1. Gate the only worker.
 * 2. Queue work before orderly shutdown.
 * 3. Release the gate so the queue drains.
 *
 * Architecture diagram:
 * <pre>{@code
 * Owner -> shutdown -> worker exit -> termination
 * }</pre>
 *
 * Real-world use case: Drain accepted jobs during application shutdown.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Interview questions: What controls shutdown with queued tasks in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] accepted before shutdown
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P09_ShutdownWithQueuedTasks {
    public static void main(String[] args) throws Exception {
        // Gate the only worker.
        try (var pool = Executors.newSingleThreadExecutor()) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            pool.execute(() -> log("accepted before shutdown"));
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            // Let the blocked task finish so the executor can drain.
            release.countDown();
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
