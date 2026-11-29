package com.example.example.executorservice.module05_runnable_callable;

import java.io.IOException;
import java.util.concurrent.*;

/**
 * Topic: Runnable Checked Exception Handling
 *
 * Difficulty: Beginner
 *
 * What is it?
 * run cannot declare a checked IOException.
 *
 * Why do we need it?
 * Represent background work as a value or side effect.
 *
 * How does it work internally?
 * Handle it locally or translate it and observe failure.
 *
 * Step-by-step execution:
 * 1. Simulate a checked read failure.
 * 2. Handle it within run.
 * 3. Print the diagnostic.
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
 * Interview questions: How can a Runnable deal with a checked read failure?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] simulated read failure
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P04_RunnableCheckedExceptionHandling {
    public static void main(String[] args) throws Exception {
        // Simulate a checked read failure.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Runnable action = () -> {
                try { throw new IOException("simulated read failure"); }
                catch (IOException failed) { log(failed.getMessage()); }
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
