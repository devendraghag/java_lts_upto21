package com.example.example.executorservice.module15_forkjoin;

import java.util.concurrent.*;

/**
 * Topic: Fork Join Pool Basic
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A ForkJoinPool schedules external submissions and internally forked subtasks.
 *
 * Why do we need it?
 * Divide CPU work into independent ranges.
 *
 * How does it work internally?
 * A ForkJoinPool schedules external submissions and internally forked subtasks.
 *
 * Step-by-step execution:
 * 1. Create a private fork/join pool.
 * 2. Submit a thread-name probe.
 * 3. Join its result.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> split -> worker deques -> join -> result
 * }</pre>
 *
 * Real-world use case: Divide CPU work into independent ranges.
 *
 * Advantages: Idle workers can steal available subtasks.
 *
 * Disadvantages: Splitting tiny jobs can cost more than useful work.
 *
 * Common mistakes: Blocking workers while runnable work waits.
 *
 * Interview questions: What controls fork join pool basic in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] ForkJoinPool-1-worker-1
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P01_ForkJoinPoolBasic {
    public static void main(String[] args) throws Exception {
        // Create a private fork/join pool.
        try (var pool = new ForkJoinPool(2)) {
            log(pool.submit(() -> Thread.currentThread().getName()).join());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
