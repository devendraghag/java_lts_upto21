package com.example.example.executorservice.module08_lifecycle;

import java.util.concurrent.*;

/**
 * Topic: Graceful Shutdown
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Stop admission, allow a grace period, then request interruption.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * Preserve interruption of the owner.
 *
 * Step-by-step execution:
 * 1. Stop admitting work.
 * 2. Wait within the grace period.
 * 3. Interrupt remaining work if the budget expires.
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
 * Interview questions: What controls graceful shutdown in this program? Which assumption about
 * execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] persisted
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P07_GracefulShutdownExample {
    public static void main(String[] args) throws Exception {
        // Stop admitting work.
        try (var pool = Executors.newFixedThreadPool(2)) {
            pool.execute(() -> log(io("persisted")));
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            try {
                if (!pool.awaitTermination(1, TimeUnit.SECONDS)) {
                    log("returned tasks=" + pool.shutdownNow().size());
                    log("stopped=" + pool.awaitTermination(1, TimeUnit.SECONDS));
                }
            } catch (InterruptedException stopped) {
                pool.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    // Stand-in for a blocking downstream call. No network access is needed.
    private static String io(String result) {
        try {
            Thread.sleep(20);
            return result;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new CancellationException("Call interrupted");
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
