package com.example.example.executorservice.module01_basics;

import java.util.concurrent.*;

/**
 * Topic: Thread Vs Executor Service
 *
 * Difficulty: Beginner
 *
 * What is it?
 * Thread starts one dedicated execution.
 *
 * Why do we need it?
 * Run independent reports.
 *
 * How does it work internally?
 * An executor owns worker creation and shutdown across many submissions.
 *
 * Step-by-step execution:
 * 1. Give the same task to a new thread.
 * 2. Join the dedicated thread.
 * 3. Submit the task to an owned executor.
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
 * Interview questions: What controls thread vs executor service in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [manual] receipt
 * [pool-1-thread-1] receipt
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P07_ThreadVsExecutorService {
    public static void main(String[] args) throws Exception {
        // Give the same task to a new thread.
        Runnable task = () -> log("receipt");
        Thread worker = new Thread(task, "manual");
        worker.start();
        worker.join();
        try (var pool = Executors.newSingleThreadExecutor()) {
            pool.execute(task);
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
