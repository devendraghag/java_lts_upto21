package com.example.example.executorservice.module03_threadpools;

import java.util.concurrent.*;

/**
 * Topic: Fixed Thread Pool Basic
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A fixed pool starts workers on demand up to its fixed size.
 *
 * Why do we need it?
 * Process a known finite batch with fixed concurrency.
 *
 * How does it work internally?
 * Idle workers remain available. The default factory creates platform workers lazily up to n. Busy
 * workers leave tasks in an effectively unbounded LinkedBlockingQueue. Idle workers are reused
 * until shutdown. The default handler rejects after shutdown.
 *
 * Step-by-step execution:
 * 1. Construct two-worker capacity.
 * 2. Submit one order.
 * 3. Close after dispatch.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> pool policy -> workers -> tasks
 * }</pre>
 *
 * Real-world use case: Choose execution capacity for a service.
 *
 * Advantages: A fixed worker budget limits concurrent work.
 *
 * Disadvantages: A sustained arrival surplus can grow the queue and retained memory.
 *
 * Common mistakes: Assuming all factories use a bounded FIFO queue.
 *
 * Interview questions: What controls fixed thread pool basic in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] first order
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P01_FixedThreadPoolBasic {
    public static void main(String[] args) throws Exception {
        // Construct two-worker capacity.
        try (var pool = Executors.newFixedThreadPool(2)) {
            pool.execute(() -> log("first order"));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
