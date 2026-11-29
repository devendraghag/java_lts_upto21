package com.example.example.executorservice.module01_basics;

import java.util.concurrent.*;

/**
 * Topic: Thread Reuse
 *
 * Difficulty: Beginner
 *
 * What is it?
 * One worker takes each waiting task in turn.
 *
 * Why do we need it?
 * Run independent reports.
 *
 * How does it work internally?
 * Reuse avoids three separate thread starts.
 *
 * Step-by-step execution:
 * 1. Submit three numbered tasks.
 * 2. Let one worker take them in turn.
 * 3. Compare the printed thread names.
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
 * Interview questions: How can three tasks run on one thread?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] task 1
 * [pool-1-thread-1] task 2
 * [pool-1-thread-1] task 3
 * </pre>
 * The single worker prints tasks 1, 2 and 3 in submission order.
 */
public class P09_ThreadReuseExample {
    public static void main(String[] args) throws Exception {
        // Submit three numbered tasks.
        try (var pool = Executors.newSingleThreadExecutor()) {
            for (int id = 1; id <= 3; id++) {
                int task = id;
                pool.execute(() -> log("task " + task));
            }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
