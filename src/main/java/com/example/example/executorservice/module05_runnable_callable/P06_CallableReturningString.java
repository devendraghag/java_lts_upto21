package com.example.example.executorservice.module05_runnable_callable;

import java.util.concurrent.*;

/**
 * Topic: Callable Returning String
 *
 * Difficulty: Beginner
 *
 * What is it?
 * A typed Future returns a String without casting.
 *
 * Why do we need it?
 * Represent background work as a value or side effect.
 *
 * How does it work internally?
 * A typed Future returns a String without casting.
 *
 * Step-by-step execution:
 * 1. Build a receipt string on a worker.
 * 2. Return it from call.
 * 3. Read the typed result.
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
 * Interview questions: What controls callable returning string in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] invoice-7
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P06_CallableReturningString {
    public static void main(String[] args) throws Exception {
        // Build a receipt string on a worker.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Callable<String> task = () -> "invoice-" + 7;
            log(pool.submit(task).get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
