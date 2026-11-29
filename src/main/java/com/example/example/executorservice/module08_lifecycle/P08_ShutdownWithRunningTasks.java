package com.example.example.executorservice.module08_lifecycle;

import java.util.concurrent.*;

/**
 * Topic: Shutdown With Running Tasks
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Orderly shutdown preserves the running task until it finishes.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * Orderly shutdown preserves the running task until it finishes.
 *
 * Step-by-step execution:
 * 1. Wait for the first task to enter.
 * 2. Shut down while it is gated.
 * 3. Release it to finish normally.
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
 * Interview questions: What controls shutdown with running tasks in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] still draining=true
 * [pool-1-thread-1] finished
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P08_ShutdownWithRunningTasks {
    public static void main(String[] args) throws Exception {
        // Wait for the first task to enter.
        try (var pool = Executors.newFixedThreadPool(2)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            var running = new CountDownLatch(1);
            pool.execute(() -> { running.countDown(); await(release); log("finished"); });
            await(running);
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            log("still draining=" + !pool.isTerminated());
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
