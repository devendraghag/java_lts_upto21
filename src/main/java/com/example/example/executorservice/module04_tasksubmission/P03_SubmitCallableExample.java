package com.example.example.executorservice.module04_tasksubmission;

import java.util.concurrent.*;

/**
 * Topic: Submit Callable
 *
 * Difficulty: Beginner
 *
 * What is it?
 * submit wraps a Callable in a RunnableFuture that stores its return value.
 *
 * Why do we need it?
 * Dispatch a job and observe its outcome.
 *
 * How does it work internally?
 * submit wraps a Callable in a RunnableFuture that stores its return value.
 *
 * Step-by-step execution:
 * 1. Define a typed calculation.
 * 2. Submit the Callable.
 * 3. Read the integer result.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> execute / submit -> worker -> task
 * }</pre>
 *
 * Real-world use case: Dispatch a job and observe its outcome.
 *
 * Advantages: A Future transfers results and failures to the caller.
 *
 * Disadvantages: Result tracking adds allocation and observation costs.
 *
 * Common mistakes: Ignoring submitted Futures hides failures.
 *
 * Interview questions: What controls submit callable in this program? Which part would you change
 * for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 42
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P03_SubmitCallableExample {
    public static void main(String[] args) throws Exception {
        // Define a typed calculation.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Callable<Integer> total = () -> 6 * 7;
            log(pool.submit(total).get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
