package com.example.example.executorservice.module05_runnable_callable;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Runnable Multiple Tasks
 *
 * Difficulty: Beginner
 *
 * What is it?
 * Each lambda captures its own item.
 *
 * Why do we need it?
 * Represent background work as a value or side effect.
 *
 * How does it work internally?
 * Multiple workers may finish in a different order.
 *
 * Step-by-step execution:
 * 1. Capture each item separately.
 * 2. Dispatch all items.
 * 3. Observe independent worker progress.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task definition -> executor -> run / call
 * }</pre>
 *
 * Real-world use case: Represent background work as a value or side effect.
 *
 * Advantages: Task logic stays independent of thread management.
 *
 * Disadvantages: Checked failures must fit the functional interface.
 *
 * Common mistakes: Using execute with a bare Callable fails to compile.
 *
 * Interview questions: What controls runnable multiple tasks in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-2] receipt
 * [pool-1-thread-1] invoice
 * [pool-1-thread-2] summary
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P03_RunnableMultipleTasks {
    public static void main(String[] args) throws Exception {
        // Capture each item separately.
        try (var pool = Executors.newFixedThreadPool(2)) {
            for (String item : List.of("invoice", "receipt", "summary")) {
                pool.execute(() -> log(item));
            }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
