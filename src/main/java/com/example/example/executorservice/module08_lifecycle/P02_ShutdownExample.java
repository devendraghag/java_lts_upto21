package com.example.example.executorservice.module08_lifecycle;

import java.util.concurrent.*;

/**
 * Topic: Shutdown
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * shutdown closes admission and lets accepted work drain.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * shutdown closes admission and lets accepted work drain.
 *
 * Step-by-step execution:
 * 1. Submit work before shutdown.
 * 2. Close admission.
 * 3. Observe state while accepted work drains.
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
 * Interview questions: Does shutdown wait for accepted work?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] accepted
 * [main] admission closed=true
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P02_ShutdownExample {
    public static void main(String[] args) throws Exception {
        // Submit work before shutdown.
        try (var pool = Executors.newFixedThreadPool(2)) {
            pool.execute(() -> log("accepted"));
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            log("admission closed=" + pool.isShutdown());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
