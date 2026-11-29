package com.example.example.executorservice.module09_threadpoolexecutor;

import java.util.concurrent.*;

/**
 * Topic: Custom Thread Pool Executor
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Constructor arguments define worker limits, waiting capacity and rejection policy.
 *
 * Why do we need it?
 * Limit concurrent and waiting orders.
 *
 * How does it work internally?
 * Constructor arguments define worker limits, waiting capacity and rejection policy.
 *
 * Step-by-step execution:
 * 1. Construct a bounded executor.
 * 2. Read core and maximum limits.
 * 3. Run a probe and sample status.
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
 * Interview questions: What controls custom thread pool executor in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] core=2 max=4
 * [pool-1-thread-1] first task
 * [main] workers=1 active~0 queued=0
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P01_CustomThreadPoolExecutor {
    public static void main(String[] args) throws Exception {
        // Construct a bounded executor.
        try (var pool = configured()) {
            log("core=" + pool.getCorePoolSize() + " max=" + pool.getMaximumPoolSize());
            pool.submit(() -> log("first task")).get();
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
