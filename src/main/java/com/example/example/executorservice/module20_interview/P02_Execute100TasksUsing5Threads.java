package com.example.example.executorservice.module20_interview;

import java.util.concurrent.*;

/**
 * Topic: Execute100 Tasks Using5 Threads
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A five-worker pool bounds simultaneous execution.
 *
 * Why do we need it?
 * Run 100 tasks with at most five simultaneous workers.
 *
 * How does it work internally?
 * A latch counts tasks independently of worker count.
 *
 * Step-by-step execution:
 * 1. Submit one hundred tasks to five workers.
 * 2. Count every completion.
 * 3. List the participating threads.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: invokeAll and inspect each result.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Interview questions: Run 100 tasks with at most five simultaneous workers. Follow-up: How would
 * you detect one failed task as well as count completion?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 100 complete on [pool-1-thread-1, pool-1-thread-3, pool-1-thread-2, pool-1-thread-5, pool-1-thread-4]
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P02_Execute100TasksUsing5Threads {
    public static void main(String[] args) throws Exception {
        // Submit one hundred tasks to five workers.
        try (var pool = Executors.newFixedThreadPool(5)) {
            var threads = ConcurrentHashMap.<String>newKeySet();
            var done = new CountDownLatch(100);
            for (int i = 0; i < 100; i++) pool.execute(() -> {
                threads.add(Thread.currentThread().getName());
                done.countDown();
            });
            await(done);
            log("100 complete on " + threads);
        }
    }

    private static void await(CountDownLatch gate) {
        try {
            if (!gate.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Gate timed out");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
