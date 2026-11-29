package com.example.example.executorservice.module08_lifecycle;

import java.util.concurrent.*;

/**
 * Topic: Shutdown Now
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * shutdownNow interrupts workers and drains queued Runnables.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * Returned tasks have not started.
 *
 * Step-by-step execution:
 * 1. Confirm the worker has entered.
 * 2. Queue another task and request immediate shutdown.
 * 3. Count the never-started jobs.
 *
 * Architecture diagram:
 * <pre>{@code
 * Owner -> shutdown -> worker exit -> termination
 * }</pre>
 *
 * Real-world use case: Drain accepted jobs during application shutdown.
 *
 * Advantages: Lifecycle signals distinguish closed admission from complete termination.
 *
 * Disadvantages: Uncooperative tasks can outlive a shutdown request.
 *
 * Common mistakes: Closing clients while accepted tasks still need them.
 *
 * Interview questions: What does the list returned by shutdownNow contain?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] never started=1
 * [pool-1-thread-1] worker leaving
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P03_ShutdownNowExample {
    public static void main(String[] args) throws Exception {
        // Confirm the worker has entered.
        try (var pool = Executors.newSingleThreadExecutor()) {
            var started = new CountDownLatch(1);
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> { started.countDown(); await(release); log("worker leaving"); });
            await(started);
            pool.execute(() -> log("queued"));
            try { log("never started=" + pool.shutdownNow().size()); }
            finally { release.countDown(); }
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
