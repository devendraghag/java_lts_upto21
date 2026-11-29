package com.example.example.executorservice.module02_architecture;

import java.util.concurrent.*;

/**
 * Topic: Prestart Core Thread
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Prestarting starts idle core workers before the first task arrives.
 *
 * Why do we need it?
 * Trace which component owns thread creation.
 *
 * How does it work internally?
 * This trades startup resources for lower first-task latency.
 *
 * Step-by-step execution:
 * 1. Call prestartAllCoreThreads.
 * 2. Read its returned count.
 * 3. Inspect the idle workers.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> executor -> Worker -> task
 * }</pre>
 *
 * Real-world use case: Trace which component owns thread creation.
 *
 * Advantages: Public hooks and metrics expose pool behavior.
 *
 * Disadvantages: Runtime classes may differ across JDKs.
 *
 * Common mistakes: Casting every factory result to ThreadPoolExecutor can fail.
 *
 * Interview questions: What controls prestart core thread in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] started=2
 * [main] workers=2 active~2 queued=0
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P09_PrestartCoreThreadExample {
    public static void main(String[] args) throws Exception {
        // Call prestartAllCoreThreads.
        try (var pool = configured()) {
            log("started=" + pool.prestartAllCoreThreads());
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
