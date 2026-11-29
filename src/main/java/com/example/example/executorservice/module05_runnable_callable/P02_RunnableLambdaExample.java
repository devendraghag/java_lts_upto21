package com.example.example.executorservice.module05_runnable_callable;

import java.util.concurrent.*;

/**
 * Topic: Runnable Lambda
 *
 * Difficulty: Beginner
 *
 * What is it?
 * Target typing turns this no-argument lambda into a Runnable.
 *
 * Why do we need it?
 * Represent background work as a value or side effect.
 *
 * How does it work internally?
 * Target typing turns this no-argument lambda into a Runnable.
 *
 * Step-by-step execution:
 * 1. Assign a lambda to Runnable.
 * 2. Pass it to execute.
 * 3. Read the worker log.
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
 * Interview questions: How does Java know that a lambda implements Runnable?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] send message
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P02_RunnableLambdaExample {
    public static void main(String[] args) throws Exception {
        // Assign a lambda to Runnable.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Runnable action = () -> log("send message");
            pool.execute(action);
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
