package com.example.example.executorservice.module12_scheduling;

import java.util.concurrent.*;

/**
 * Topic: Scheduled Executor Basic
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A ScheduledFuture tracks delayed work and exposes ordinary Future completion.
 *
 * Why do we need it?
 * Schedule a periodic maintenance job.
 *
 * How does it work internally?
 * A ScheduledFuture tracks delayed work and exposes ordinary Future completion.
 *
 * Step-by-step execution:
 * 1. Schedule an immediate action.
 * 2. Get its completion handle.
 * 3. Wait for the action.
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
 * Interview questions: What controls scheduled executor basic in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] ready
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P01_ScheduledExecutorBasic {
    public static void main(String[] args) throws Exception {
        // Schedule an immediate action.
        try (var pool = Executors.newScheduledThreadPool(2)) {
            ScheduledFuture<?> handle = pool.schedule(() -> log("ready"), 0, TimeUnit.MILLISECONDS);
            handle.get();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
