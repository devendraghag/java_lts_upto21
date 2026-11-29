package com.example.example.executorservice.module04_tasksubmission;

import java.util.concurrent.*;

/**
 * Topic: Execute Runnable
 *
 * Difficulty: Beginner
 *
 * What is it?
 * execute returns void because its contract only dispatches a Runnable.
 *
 * Why do we need it?
 * Dispatch a job and observe its outcome.
 *
 * How does it work internally?
 * execute returns void because its contract only dispatches a Runnable.
 *
 * Step-by-step execution:
 * 1. Dispatch a side effect.
 * 2. Observe the worker log.
 * 3. Drain the executor.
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
 * Interview questions: Why is there no result to inspect after execute?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] sent
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P01_ExecuteRunnableExample {
    public static void main(String[] args) throws Exception {
        // Dispatch a side effect.
        try (var pool = Executors.newFixedThreadPool(2)) {
            pool.execute(() -> log("sent"));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
