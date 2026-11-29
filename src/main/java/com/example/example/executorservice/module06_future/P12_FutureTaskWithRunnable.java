package com.example.example.executorservice.module06_future;

import java.util.concurrent.*;

/**
 * Topic: Future Task With Runnable
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A FutureTask adapts Runnable plus a predefined result to a runnable completion handle.
 *
 * Why do we need it?
 * Track work submitted through an execute-only boundary.
 *
 * How does it work internally?
 * A FutureTask adapts Runnable plus a predefined result to a runnable completion handle.
 *
 * Step-by-step execution:
 * 1. Wrap a side effect with a success value.
 * 2. Run the wrapper.
 * 3. Read the completion result.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> Future -> completion state -> result
 * }</pre>
 *
 * Real-world use case: Coordinate an asynchronous lookup.
 *
 * Advantages: One wrapper supplies Runnable execution and Future result access.
 *
 * Disadvantages: Retaining handles unnecessarily keeps outcomes reachable.
 *
 * Common mistakes: Wrapping the wrapper in a second submit and inspecting the wrong Future.
 *
 * Interview questions: What controls future task with runnable in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] run
 * [main] done
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P12_FutureTaskWithRunnable {
    public static void main(String[] args) throws Exception {
        // Wrap a side effect with a success value.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var wrapper = new FutureTask<>(() -> log("run"), "done");
            pool.execute(wrapper);
            log(wrapper.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
