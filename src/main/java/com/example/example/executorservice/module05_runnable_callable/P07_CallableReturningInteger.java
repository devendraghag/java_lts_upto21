package com.example.example.executorservice.module05_runnable_callable;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Callable Returning Integer
 *
 * Difficulty: Beginner
 *
 * What is it?
 * Callable can calculate a subtotal independently.
 *
 * Why do we need it?
 * Represent background work as a value or side effect.
 *
 * How does it work internally?
 * Callable can calculate a subtotal independently.
 *
 * Step-by-step execution:
 * 1. Calculate the sum on a worker.
 * 2. Return its Integer.
 * 3. Read the subtotal.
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
 * Interview questions: What controls callable returning integer in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 12
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P07_CallableReturningInteger {
    public static void main(String[] args) throws Exception {
        // Calculate the sum on a worker.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Callable<Integer> task = () -> List.of(3, 4, 5).stream().mapToInt(Integer::intValue).sum();
            log(pool.submit(task).get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
