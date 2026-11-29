package com.example.example.executorservice.module09_threadpoolexecutor;

import java.util.concurrent.*;

/**
 * Topic: Keep Alive Time
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Keep-alive limits excess idle worker lifetime.
 *
 * Why do we need it?
 * Limit concurrent and waiting orders.
 *
 * How does it work internally?
 * Busy workers are never removed by this timer.
 *
 * Step-by-step execution:
 * 1. Read the configured idle lifetime.
 * 2. Set a shorter duration.
 * 3. Read the converted value.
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
 * Interview questions: What controls keep alive time in this program? Which part would you change
 * for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] keep-alive seconds=60
 * [main] updated ms=100
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P04_KeepAliveTimeExample {
    public static void main(String[] args) throws Exception {
        // Read the configured idle lifetime.
        try (var pool = configured()) {
            log("keep-alive seconds=" + pool.getKeepAliveTime(TimeUnit.SECONDS));
            pool.setKeepAliveTime(100, TimeUnit.MILLISECONDS);
            log("updated ms=" + pool.getKeepAliveTime(TimeUnit.MILLISECONDS));
        }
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
