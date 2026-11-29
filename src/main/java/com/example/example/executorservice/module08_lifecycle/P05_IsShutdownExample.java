package com.example.example.executorservice.module08_lifecycle;

import java.util.concurrent.*;

/**
 * Topic: Is Shutdown
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * isShutdown tells whether admission has closed, even while work remains.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * isShutdown tells whether admission has closed, even while work remains.
 *
 * Step-by-step execution:
 * 1. Inspect admission state.
 * 2. Call shutdown.
 * 3. Inspect admission state again.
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
 * Interview questions: What controls is shutdown in this program? Which assumption about execution
 * would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] false
 * [main] true
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P05_IsShutdownExample {
    public static void main(String[] args) throws Exception {
        // Inspect admission state.
        try (var pool = Executors.newFixedThreadPool(2)) {
            log(pool.isShutdown());
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            log(pool.isShutdown());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
