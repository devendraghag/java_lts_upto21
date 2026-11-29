package com.example.example.executorservice.module01_basics;

import java.util.concurrent.*;

/**
 * Topic: First Executor Service
 *
 * Difficulty: Beginner
 *
 * What is it?
 * ExecutorService accepts work and manages its lifetime.
 *
 * Why do we need it?
 * Run independent reports.
 *
 * How does it work internally?
 * Leaving the resource block waits for accepted tasks.
 *
 * Step-by-step execution:
 * 1. Create a single-worker executor.
 * 2. Dispatch a greeting.
 * 3. Leave the scope to drain the worker.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task -> Thread.start -> run -> join
 * }</pre>
 *
 * Real-world use case: Run independent reports.
 *
 * Advantages: Separates task code from scheduling.
 *
 * Disadvantages: Thread startup and coordination cost time.
 *
 * Common mistakes: Calling run directly executes on the caller.
 *
 * Interview questions: What controls first executor service in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] hello
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P08_FirstExecutorServiceExample {
    public static void main(String[] args) throws Exception {
        // Create a single-worker executor.
        try (var pool = Executors.newSingleThreadExecutor()) {
            pool.execute(() -> log("hello"));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
