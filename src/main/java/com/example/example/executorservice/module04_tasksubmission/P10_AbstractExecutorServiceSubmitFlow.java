package com.example.example.executorservice.module04_tasksubmission;

import java.util.concurrent.*;

/**
 * Topic: Abstract Executor Service Submit Flow
 *
 * Difficulty: Beginner
 *
 * What is it?
 * Inherited submit calls newTaskFor, passes the resulting FutureTask to execute, and returns the
 * same handle.
 *
 * Why do we need it?
 * Dispatch a job and observe its outcome.
 *
 * How does it work internally?
 * Inherited submit calls newTaskFor, passes the resulting FutureTask to execute, and returns the
 * same handle.
 *
 * Step-by-step execution:
 * 1. Submit the callable.
 * 2. Log its execution thread.
 * 3. Inspect the returned wrapper and value.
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
 * Interview questions: What controls abstract executor service submit flow in this program? Which
 * part would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] inside call
 * [main] FutureTask stored 42
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P10_AbstractExecutorServiceSubmitFlow {
    public static void main(String[] args) throws Exception {
        // Submit the callable.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var result = pool.submit(() -> { log("inside call"); return 42; });
            log(result.getClass().getSimpleName() + " stored " + result.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
