package com.example.example.executorservice.module09_threadpoolexecutor;

import java.util.concurrent.*;

/**
 * Topic: Allow Core Thread Timeout
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Core workers may retire on idle timeout when explicitly enabled with a positive keep-alive time.
 *
 * Why do we need it?
 * Compare elapsed time for alternative execution strategies.
 *
 * How does it work internally?
 * Core workers may retire on idle timeout when explicitly enabled with a positive keep-alive time.
 *
 * Step-by-step execution:
 * 1. Enable core timeout with positive keep-alive.
 * 2. Prestart workers.
 * 3. Poll for their idle retirement.
 *
 * Architecture diagram:
 * <pre>{@code
 * Submit -> core -> queue -> extra worker -> rejection
 * }</pre>
 *
 * Real-world use case: Limit concurrent and waiting orders.
 *
 * Advantages: A monotonic elapsed clock is suitable for measuring intervals.
 *
 * Disadvantages: JIT, GC, scheduling and startup can dominate short measurements.
 *
 * Common mistakes: Publishing one run as a production throughput guarantee.
 *
 * Interview questions: Can core workers retire while the pool is still open?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] workers=0 active~0 queued=0
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P05_AllowCoreThreadTimeout {
    public static void main(String[] args) throws Exception {
        // Enable core timeout with positive keep-alive.
        try (var pool = configured()) {
            pool.setKeepAliveTime(20, TimeUnit.MILLISECONDS);
            pool.allowCoreThreadTimeOut(true);
            pool.prestartAllCoreThreads();
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (pool.getPoolSize() > 0 && System.nanoTime() < deadline) TimeUnit.MILLISECONDS.sleep(5);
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
