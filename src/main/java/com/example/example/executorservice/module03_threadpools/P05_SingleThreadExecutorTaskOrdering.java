package com.example.example.executorservice.module03_threadpools;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Single Thread Executor Task Ordering
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Sequential submissions execute in order on the single worker.
 *
 * Why do we need it?
 * Serialize independent audit-file appends within one process.
 *
 * How does it work internally?
 * Sequential submissions execute in order on the single worker. The factory wraps a one-worker
 * executor. It creates a platform worker on demand, queues additional submissions FIFO and reuses
 * the idle worker. The default handler rejects after shutdown.
 *
 * Step-by-step execution:
 * 1. Submit open, write and close in order.
 * 2. Use one worker throughout.
 * 3. Read the ordered log.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> pool policy -> workers -> tasks
 * }</pre>
 *
 * Real-world use case: Choose execution capacity for a service.
 *
 * Advantages: One worker preserves serial execution across tasks.
 *
 * Disadvantages: A slow task delays every following job.
 *
 * Common mistakes: Assuming all factories use a bounded FIFO queue.
 *
 * Interview questions: When is submission order also execution order?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] open
 * [pool-1-thread-1] write
 * [pool-1-thread-1] close
 * </pre>
 * The single worker prints open, write and close in that order.
 */
public class P05_SingleThreadExecutorTaskOrdering {
    public static void main(String[] args) throws Exception {
        // Submit open, write and close in order.
        try (var pool = Executors.newSingleThreadExecutor()) {
            for (String step : List.of("open", "write", "close")) {
                pool.execute(() -> log(step));
            }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
