package com.example.example.executorservice.module05_runnable_callable;

import java.util.concurrent.*;

/**
 * Topic: Callable Returning Custom Object
 *
 * Difficulty: Beginner
 *
 * What is it?
 * A record transports related result fields together.
 *
 * Why do we need it?
 * Represent background work as a value or side effect.
 *
 * How does it work internally?
 * A record transports related result fields together.
 *
 * Step-by-step execution:
 * 1. Construct a receipt record in call.
 * 2. Return it through a Future.
 * 3. Inspect its fields in the output.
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
 * Interview questions: How can a worker return two related result fields?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] Receipt[order=7, total=42]
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P08_CallableReturningCustomObject {
    public static void main(String[] args) throws Exception {
        // Construct a receipt record in call.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Callable<Receipt> task = () -> new Receipt(7, 42);
            log(pool.submit(task).get());
        }
    }

    private record Receipt(int order, int total) {}

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
