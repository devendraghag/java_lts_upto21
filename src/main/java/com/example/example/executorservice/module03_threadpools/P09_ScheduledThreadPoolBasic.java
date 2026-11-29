package com.example.example.executorservice.module03_threadpools;

import java.util.concurrent.*;

/**
 * Topic: Scheduled Thread Pool Basic
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A scheduled pool orders tasks by eligibility time and uses core workers.
 *
 * Why do we need it?
 * Run periodic checks or a one-time reminder.
 *
 * How does it work internally?
 * A scheduled pool orders tasks by eligibility time and uses core workers. A scheduled pool
 * creates reusable platform workers up to its core target as work arrives. Busy workers leave
 * tasks in an unbounded delay-ordered queue. Core workers normally remain idle between jobs. New
 * submissions after shutdown are rejected by default.
 *
 * Step-by-step execution:
 * 1. Schedule a job with zero delay.
 * 2. Wait for its handle.
 * 3. Close the scheduler.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> pool policy -> workers -> tasks
 * }</pre>
 *
 * Real-world use case: Choose execution capacity for a service.
 *
 * Advantages: A worker sleeps until eligible work exists.
 *
 * Disadvantages: Long jobs delay other eligible tasks, especially with a single scheduler worker.
 *
 * Common mistakes: Assuming all factories use a bounded FIFO queue.
 *
 * Interview questions: What controls scheduled thread pool basic in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] maintenance
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P09_ScheduledThreadPoolBasic {
    public static void main(String[] args) throws Exception {
        // Schedule a job with zero delay.
        try (var pool = Executors.newScheduledThreadPool(2)) {
            pool.schedule(() -> log("maintenance"), 0, TimeUnit.MILLISECONDS).get();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
