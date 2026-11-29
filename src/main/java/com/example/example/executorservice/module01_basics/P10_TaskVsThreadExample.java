package com.example.example.executorservice.module01_basics;

import java.util.concurrent.*;

/**
 * Topic: Task Vs Thread
 *
 * Difficulty: Beginner
 *
 * What is it?
 * A task is an instruction.
 *
 * Why do we need it?
 * Run independent reports.
 *
 * How does it work internally?
 * The same Runnable can run on main and later on a pool worker.
 *
 * Step-by-step execution:
 * 1. Call the task on main.
 * 2. Submit the same object to a worker.
 * 3. Wait for the second invocation.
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
 * Interview questions: Can the same task run on main and on a pool worker?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] invoice
 * [pool-1-thread-1] invoice
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P10_TaskVsThreadExample {
    public static void main(String[] args) throws Exception {
        // Call the task on main.
        Runnable invoice = () -> log("invoice");
        invoice.run();
        try (var pool = Executors.newSingleThreadExecutor()) {
            pool.submit(invoice).get();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
