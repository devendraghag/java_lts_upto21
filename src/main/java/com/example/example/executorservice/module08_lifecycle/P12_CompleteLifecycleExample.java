package com.example.example.executorservice.module08_lifecycle;

import java.util.concurrent.*;

/**
 * Topic: Complete Lifecycle
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * RUNNING accepts work.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * SHUTDOWN drains it and STOP requests interruption. TIDYING runs the termination hook before
 * TERMINATED.
 *
 * Step-by-step execution:
 * 1. Inspect the open state.
 * 2. Shut down with work pending.
 * 3. Release and wait for termination.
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
 * Interview questions: What controls complete lifecycle in this program? Which assumption about
 * execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] RUNNING=true
 * [main] SHUTDOWN=true
 * [main] TERMINATED=true
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P12_CompleteLifecycleExample {
    public static void main(String[] args) throws Exception {
        // Inspect the open state.
        try (var pool = Executors.newFixedThreadPool(2)) {
            log("RUNNING=" + !pool.isShutdown());
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            log("SHUTDOWN=" + pool.isShutdown());
            // Let the blocked task finish so the executor can drain.
            release.countDown();
            pool.awaitTermination(2, TimeUnit.SECONDS);
            log("TERMINATED=" + pool.isTerminated());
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
