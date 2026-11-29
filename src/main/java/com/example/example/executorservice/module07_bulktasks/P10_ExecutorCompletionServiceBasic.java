package com.example.example.executorservice.module07_bulktasks;

import java.util.concurrent.*;

/**
 * Topic: Executor Completion Service Basic
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * ExecutorCompletionService publishes completed Futures to a completion queue.
 *
 * Why do we need it?
 * Stream independent results as they become available.
 *
 * How does it work internally?
 * take returns the next available handle.
 *
 * Step-by-step execution:
 * 1. Submit a calculation to the completion service.
 * 2. Take its finished handle.
 * 3. Read the result.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> group of tasks -> result collector
 * }</pre>
 *
 * Real-world use case: Query multiple replicas or gather batch results.
 *
 * Advantages: A slow early submission cannot block consumption of a later result.
 *
 * Disadvantages: The collector must still handle failures and count completions.
 *
 * Common mistakes: Confusing the first completed result with the first successful result.
 *
 * Interview questions: What controls executor completion service basic in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 42
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P10_ExecutorCompletionServiceBasic {
    public static void main(String[] args) throws Exception {
        // Submit a calculation to the completion service.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var completions = new ExecutorCompletionService<Integer>(pool);
            completions.submit(() -> 42);
            log(completions.take().get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
