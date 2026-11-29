package com.example.example.executorservice.module02_architecture;

import java.util.concurrent.*;

/**
 * Topic: Lazy Thread Creation
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Configured core size is a target.
 *
 * Why do we need it?
 * Trace which component owns thread creation.
 *
 * How does it work internally?
 * The constructor creates no workers by default.
 *
 * Step-by-step execution:
 * 1. Read the pool size before submission.
 * 2. Run the first task.
 * 3. Sample the pool again.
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
 * Interview questions: Does a core size of two create two threads at construction?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] workers=0 active~0 queued=0
 * [pool-1-thread-1] first demand
 * [main] workers=1 active~0 queued=0
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P08_LazyThreadCreationExample {
    public static void main(String[] args) throws Exception {
        // Read the pool size before submission.
        try (var pool = configured()) {
            status(pool);
            pool.submit(() -> log("first demand")).get();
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
