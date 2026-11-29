package com.example.example.executorservice.module02_architecture;

import java.util.concurrent.*;

/**
 * Topic: Executors Utility Class
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Executors is a separate utility class.
 *
 * Why do we need it?
 * Trace which component owns thread creation.
 *
 * How does it work internally?
 * Its static factories construct configured implementations or wrappers.
 *
 * Step-by-step execution:
 * 1. Ask Executors for a fixed pool.
 * 2. Print the runtime type from a task.
 * 3. Close the pool.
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
 * Interview questions: Where does Executors fit in the inheritance diagram?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] ThreadPoolExecutor
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P03_ExecutorsUtilityClassExample {
    public static void main(String[] args) throws Exception {
        // Ask Executors for a fixed pool.
        try (var pool = Executors.newFixedThreadPool(2)) {
            pool.execute(() -> log(pool.getClass().getSimpleName()));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
