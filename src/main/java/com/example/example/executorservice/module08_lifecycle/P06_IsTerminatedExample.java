package com.example.example.executorservice.module08_lifecycle;

import java.util.concurrent.*;

/**
 * Topic: Is Terminated
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A pool with a gated worker cannot terminate until that worker exits.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * A pool with a gated worker cannot terminate until that worker exits.
 *
 * Step-by-step execution:
 * 1. Hold a task while shutting down.
 * 2. Check termination.
 * 3. Release the gate and check after awaiting.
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
 * Interview questions: Can isShutdown be true while isTerminated is false?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] false
 * [main] true
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P06_IsTerminatedExample {
    public static void main(String[] args) throws Exception {
        // Hold a task while shutting down.
        try (var pool = Executors.newFixedThreadPool(2)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            log(pool.isTerminated());
            // Let the blocked task finish so the executor can drain.
            release.countDown();
            pool.awaitTermination(2, TimeUnit.SECONDS);
            log(pool.isTerminated());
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
