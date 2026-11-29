package com.example.example.executorservice.module09_threadpoolexecutor;

import java.util.concurrent.*;

/**
 * Topic: Core Pool Size
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Core size is a configured threshold.
 *
 * Why do we need it?
 * Limit concurrent and waiting orders.
 *
 * How does it work internally?
 * Prestarting turns the threshold into actual waiting workers.
 *
 * Step-by-step execution:
 * 1. Read the core target and actual size.
 * 2. Prestart the core workers.
 * 3. Compare the two snapshots.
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
 * Interview questions: How does configured core size differ from current worker count?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] core target=2
 * [main] workers=0 active~0 queued=0
 * [main] workers=2 active~2 queued=0
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P02_CorePoolSizeExample {
    public static void main(String[] args) throws Exception {
        // Read the core target and actual size.
        try (var pool = configured()) {
            log("core target=" + pool.getCorePoolSize());
            status(pool);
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
