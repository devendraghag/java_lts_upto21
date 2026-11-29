package com.example.example.executorservice.module12_scheduling;

import java.util.concurrent.*;

/**
 * Topic: One Time Delayed Task
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * schedule accepts a Callable for a one-time delayed result.
 *
 * Why do we need it?
 * Schedule a periodic maintenance job.
 *
 * How does it work internally?
 * schedule accepts a Callable for a one-time delayed result.
 *
 * Step-by-step execution:
 * 1. Schedule a delayed Callable.
 * 2. Wait on its handle.
 * 3. Read the reminder.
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
 * Interview questions: Is the requested delay a guaranteed start time?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] reminder
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P02_OneTimeDelayedTask {
    public static void main(String[] args) throws Exception {
        // Schedule a delayed Callable.
        try (var pool = Executors.newScheduledThreadPool(2)) {
            var result = pool.schedule(() -> "reminder", 20, TimeUnit.MILLISECONDS);
            log(result.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
