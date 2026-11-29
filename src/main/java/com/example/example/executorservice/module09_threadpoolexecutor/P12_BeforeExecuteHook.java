package com.example.example.executorservice.module09_threadpoolexecutor;

import java.util.concurrent.*;

/**
 * Topic: Before Execute Hook
 *
 * Difficulty: Advanced
 *
 * What is it?
 * beforeExecute runs on the worker just before task.run.
 *
 * Why do we need it?
 * Limit concurrent and waiting orders.
 *
 * How does it work internally?
 * beforeExecute runs on the worker just before task.run.
 *
 * Step-by-step execution:
 * 1. Override beforeExecute.
 * 2. Dispatch one task.
 * 3. Compare hook and body output.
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
 * Interview questions: What controls before execute hook in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] starting on pool-1-thread-1
 * [pool-1-thread-1] task body
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P12_BeforeExecuteHook {
    public static void main(String[] args) throws Exception {
        // Override beforeExecute.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>()) {
            @Override protected void beforeExecute(Thread worker, Runnable task) { log("starting on " + worker.getName()); }
        }) {
            pool.execute(() -> log("task body"));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
