package com.example.example.executorservice.module02_architecture;

import java.util.concurrent.*;

/**
 * Topic: Thread Pool Executor Implementation
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * ThreadPoolExecutor implements queue admission, worker management and shutdown.
 *
 * Why do we need it?
 * Trace which component owns thread creation.
 *
 * How does it work internally?
 * ThreadPoolExecutor implements queue admission, worker management and shutdown.
 *
 * Step-by-step execution:
 * 1. Build the concrete pool.
 * 2. Wait for one task to finish.
 * 3. Sample worker and queue counts.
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
 * Interview questions: What controls thread pool executor implementation in this program? Which
 * part would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] concrete worker
 * [main] workers=1 active~0 queued=0
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P05_ThreadPoolExecutorImplementation {
    public static void main(String[] args) throws Exception {
        // Build the concrete pool.
        try (var pool = configured()) {
            pool.submit(() -> log("concrete worker")).get();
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
