package com.example.example.executorservice.module08_lifecycle;

import java.util.concurrent.*;

/**
 * Topic: Executor Without Shutdown
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * An idle core platform worker keeps waiting for work.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * The timed observation ends and the enclosing resource closes the executor.
 *
 * Step-by-step execution:
 * 1. Finish a task without closing admission.
 * 2. Observe a short termination wait.
 * 3. Close the still-open executor on scope exit.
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
 * Interview questions: Why can a finished application keep its JVM alive?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] finished task
 * [main] terminated without shutdown=false
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P01_ExecutorWithoutShutdown {
    public static void main(String[] args) throws Exception {
        // Finish a task without closing admission.
        try (var pool = Executors.newSingleThreadExecutor()) {
            pool.submit(() -> log("finished task")).get();
            log("terminated without shutdown=" + pool.awaitTermination(25, TimeUnit.MILLISECONDS));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
