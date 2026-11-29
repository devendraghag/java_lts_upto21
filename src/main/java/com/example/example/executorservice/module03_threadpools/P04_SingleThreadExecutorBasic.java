package com.example.example.executorservice.module03_threadpools;

import java.util.concurrent.*;

/**
 * Topic: Single Thread Executor Basic
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * One worker serializes state changes.
 *
 * Why do we need it?
 * Serialize independent audit-file appends within one process.
 *
 * How does it work internally?
 * A slow task delays following tasks. The factory wraps a one-worker executor. It creates a
 * platform worker on demand, queues additional submissions FIFO and reuses the idle worker. The
 * default handler rejects after shutdown.
 *
 * Step-by-step execution:
 * 1. Dispatch a write.
 * 2. Let the serial worker execute.
 * 3. Drain at scope exit.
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
 * Interview questions: What controls single thread executor basic in this program? Which
 * assumption about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] write entry
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P04_SingleThreadExecutorBasic {
    public static void main(String[] args) throws Exception {
        // Dispatch a write.
        try (var pool = Executors.newSingleThreadExecutor()) {
            pool.execute(() -> log("write entry"));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
