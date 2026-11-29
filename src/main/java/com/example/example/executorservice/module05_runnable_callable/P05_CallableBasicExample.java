package com.example.example.executorservice.module05_runnable_callable;

import java.util.concurrent.*;

/**
 * Topic: Callable Basic
 *
 * Difficulty: Beginner
 *
 * What is it?
 * Callable.call computes a value on a worker.
 *
 * Why do we need it?
 * Represent background work as a value or side effect.
 *
 * How does it work internally?
 * Callable.call computes a value on a worker.
 *
 * Step-by-step execution:
 * 1. Define a value-producing calculation.
 * 2. Submit it.
 * 3. Read the Double.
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
 * Interview questions: What controls callable basic in this program? Which part would you change
 * for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 2.5
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P05_CallableBasicExample {
    public static void main(String[] args) throws Exception {
        // Define a value-producing calculation.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Callable<Double> task = () -> 10.0 / 4;
            log(pool.submit(task).get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
