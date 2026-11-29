package com.example.example.executorservice.module09_threadpoolexecutor;

import java.util.concurrent.*;

/**
 * Topic: Dynamic Pool Size Modification
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Raise maximum before raising core beyond the old maximum.
 *
 * Why do we need it?
 * Limit concurrent and waiting orders.
 *
 * How does it work internally?
 * Reverse the order when shrinking below core.
 *
 * Step-by-step execution:
 * 1. Raise the maximum first.
 * 2. Increase the core target.
 * 3. Prestart and count the workers.
 *
 * Architecture diagram:
 * <pre>{@code
 * Submit -> core -> queue -> extra worker -> rejection
 * }</pre>
 *
 * Real-world use case: Limit concurrent and waiting orders.
 *
 * Advantages: Separate limits control service capacity and backlog.
 *
 * Disadvantages: Small capacity makes rejection more likely during bursts.
 *
 * Common mistakes: Expecting the maximum size to be reached before queueing.
 *
 * Interview questions: In which order should you raise maximum and core?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] workers=5 active~5 queued=0
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P10_DynamicPoolSizeModification {
    public static void main(String[] args) throws Exception {
        // Raise the maximum first.
        try (var pool = configured()) {
            pool.setMaximumPoolSize(6);
            pool.setCorePoolSize(5);
            pool.prestartAllCoreThreads();
            status(pool);
        }
    }

    private static void status(ThreadPoolExecutor pool) {
        log("workers=" + pool.getPoolSize() + " active~" + pool.getActiveCount()
                + " queued=" + pool.getQueue().size());
    }

    private static ThreadPoolExecutor configured() {
        return new ThreadPoolExecutor(2, 4, 60, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(3), new ThreadPoolExecutor.AbortPolicy());
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
