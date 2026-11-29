package com.example.example.executorservice.module03_threadpools;

import java.util.concurrent.*;

/**
 * Topic: Delayed Task Execution
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A delay sets the earliest eligible time.
 *
 * Why do we need it?
 * Run periodic checks or a one-time reminder.
 *
 * How does it work internally?
 * A busy worker can start later. A scheduled pool creates reusable platform workers up to its core
 * target as work arrives. Busy workers leave tasks in an unbounded delay-ordered queue. Core
 * workers normally remain idle between jobs. New submissions after shutdown are rejected by
 * default.
 *
 * Step-by-step execution:
 * 1. Record submission time.
 * 2. Schedule the delayed action.
 * 3. Read elapsed time on the worker.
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
 * Common mistakes: Publishing one run as a production throughput guarantee.
 *
 * Interview questions: What controls delayed task execution in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] elapsed ns=52285200
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P10_DelayedTaskExecution {
    public static void main(String[] args) throws Exception {
        // Record submission time.
        try (var pool = Executors.newSingleThreadScheduledExecutor()) {
            long start = System.nanoTime();
            pool.schedule(() -> log("elapsed ns=" + (System.nanoTime() - start)), 25, TimeUnit.MILLISECONDS).get();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
