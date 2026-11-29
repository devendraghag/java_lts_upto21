package com.example.example.executorservice.module03_threadpools;

import java.util.concurrent.*;

/**
 * Topic: Fixed Thread Pool Multiple Tasks
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Two workers share six tasks.
 *
 * Why do we need it?
 * Process a known finite batch with fixed concurrency.
 *
 * How does it work internally?
 * Submission order does not guarantee print order. The default factory creates platform workers
 * lazily up to n. Busy workers leave tasks in an effectively unbounded LinkedBlockingQueue. Idle
 * workers are reused until shutdown. The default handler rejects after shutdown.
 *
 * Step-by-step execution:
 * 1. Submit six independent order IDs.
 * 2. Allow two workers to take the jobs.
 * 3. Compare submission and print order.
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
 * Interview questions: What controls fixed thread pool multiple tasks in this program? Which
 * assumption about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] 1
 * [pool-1-thread-1] 3
 * [pool-1-thread-1] 4
 * [pool-1-thread-1] 5
 * [pool-1-thread-1] 6
 * [pool-1-thread-2] 2
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P02_FixedThreadPoolMultipleTasks {
    public static void main(String[] args) throws Exception {
        // Submit six independent order IDs.
        try (var pool = Executors.newFixedThreadPool(2)) {
            for (int i = 1; i <= 6; i++) {
                int order = i;
                pool.execute(() -> log(order));
            }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
