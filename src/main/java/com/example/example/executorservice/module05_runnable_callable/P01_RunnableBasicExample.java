package com.example.example.executorservice.module05_runnable_callable;

import java.util.concurrent.*;

/**
 * Topic: Runnable Basic
 *
 * Difficulty: Beginner
 *
 * What is it?
 * Runnable.run performs a side effect and returns void.
 *
 * Why do we need it?
 * Represent background work as a value or side effect.
 *
 * How does it work internally?
 * Runnable.run performs a side effect and returns void.
 *
 * Step-by-step execution:
 * 1. Implement run explicitly.
 * 2. Dispatch the Runnable.
 * 3. Observe its side effect.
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
 * Interview questions: Which task interface is suitable for a side effect?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] write receipt
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P01_RunnableBasicExample {
    public static void main(String[] args) throws Exception {
        // Implement run explicitly.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Runnable action = new Runnable() {
                public void run() { log("write receipt"); }
            };
            pool.execute(action);
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
