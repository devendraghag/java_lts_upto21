package com.example.example.executorservice.module09_threadpoolexecutor;

import java.util.concurrent.*;

/**
 * Topic: Custom Thread Factory
 *
 * Difficulty: Advanced
 *
 * What is it?
 * ThreadFactory supplies thread identity for new workers.
 *
 * Why do we need it?
 * Limit concurrent and waiting orders.
 *
 * How does it work internally?
 * Existing threads keep their names.
 *
 * Step-by-step execution:
 * 1. Install the naming factory.
 * 2. Dispatch a job.
 * 3. Read its name inside the worker.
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
 * Interview questions: What controls custom thread factory in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [orders-1] named worker
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P11_CustomThreadFactory {
    public static void main(String[] args) throws Exception {
        // Install the naming factory.
        try (var pool = configured()) {
            pool.setThreadFactory(Thread.ofPlatform().name("orders-", 1).factory());
            pool.execute(() -> log("named worker"));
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
