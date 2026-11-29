package com.example.example.executorservice.module12_scheduling;

import java.util.concurrent.*;

/**
 * Topic: Multiple Scheduled Tasks
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Distinct periodic or one-time jobs can overlap when multiple scheduler workers are available.
 *
 * Why do we need it?
 * Schedule a periodic maintenance job.
 *
 * How does it work internally?
 * Distinct periodic or one-time jobs can overlap when multiple scheduler workers are available.
 *
 * Step-by-step execution:
 * 1. Schedule two distinct jobs.
 * 2. Await both handles.
 * 3. Compare their worker names.
 *
 * Architecture diagram:
 * <pre>{@code
 * Clock -> eligible task -> scheduler worker
 * }</pre>
 *
 * Real-world use case: Schedule a periodic maintenance job.
 *
 * Advantages: Relative deadlines avoid a busy polling loop.
 *
 * Disadvantages: Worker availability can delay actual start.
 *
 * Common mistakes: Expecting real-time execution guarantees.
 *
 * Interview questions: Can distinct scheduled jobs run concurrently?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-2] report
 * [pool-1-thread-1] cleanup
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P09_MultipleScheduledTasks {
    public static void main(String[] args) throws Exception {
        // Schedule two distinct jobs.
        try (var pool = Executors.newScheduledThreadPool(2)) {
            var first = pool.schedule(() -> log("cleanup"), 10, TimeUnit.MILLISECONDS);
            var second = pool.schedule(() -> log("report"), 10, TimeUnit.MILLISECONDS);
            first.get();
            second.get();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
