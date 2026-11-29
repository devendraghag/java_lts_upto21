package com.example.example.executorservice.module08_lifecycle;

import java.util.concurrent.*;

/**
 * Topic: Await Termination
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * awaitTermination waits up to a budget after shutdown.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * Its boolean reports whether termination occurred.
 *
 * Step-by-step execution:
 * 1. Dispatch work.
 * 2. Request shutdown.
 * 3. Wait up to the supplied deadline.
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
 * Interview questions: What does a false awaitTermination result mean?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] job
 * [main] terminated=true
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P04_AwaitTerminationExample {
    public static void main(String[] args) throws Exception {
        // Dispatch work.
        try (var pool = Executors.newFixedThreadPool(2)) {
            pool.execute(() -> log("job"));
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            log("terminated=" + pool.awaitTermination(2, TimeUnit.SECONDS));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
