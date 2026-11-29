package com.example.example.executorservice.module05_runnable_callable;

import java.io.IOException;
import java.util.concurrent.*;

/**
 * Topic: Callable Checked Exception
 *
 * Difficulty: Beginner
 *
 * What is it?
 * Callable.call permits checked exceptions.
 *
 * Why do we need it?
 * Surface a worker failure to the service that owns the job.
 *
 * How does it work internally?
 * Future.get exposes them as the cause.
 *
 * Step-by-step execution:
 * 1. Throw a checked IOException in call.
 * 2. Wait through get.
 * 3. Inspect the wrapped cause.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task definition -> executor -> run / call
 * }</pre>
 *
 * Real-world use case: Represent background work as a value or side effect.
 *
 * Advantages: The caller can diagnose the original cause.
 *
 * Disadvantages: Unobserved Futures can conceal business failures.
 *
 * Common mistakes: Treating isDone as evidence of success.
 *
 * Interview questions: Where can a caller find an IOException thrown by a Callable?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] java.io.IOException: missing input
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P09_CallableCheckedException {
    public static void main(String[] args) throws Exception {
        // Throw a checked IOException in call.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Callable<String> read = () -> { throw new IOException("missing input"); };
            try { log(pool.submit(read).get()); }
            catch (ExecutionException failed) { log(failed.getCause()); }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
