package com.example.example.executorservice.module03_threadpools;

import java.util.concurrent.*;

/**
 * Topic: Thread Per Task Executor
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Each task starts a fresh thread from the supplied factory.
 *
 * Why do we need it?
 * Assign a purpose-built thread to each externally bounded job.
 *
 * How does it work internally?
 * There is no reusable worker queue. The supplied ThreadFactory creates a fresh thread per
 * accepted task. Threads exit after the job and there is no executor work queue or worker reuse.
 * Concurrency can grow with submissions. A closed executor rejects new work.
 *
 * Step-by-step execution:
 * 1. Supply a platform thread factory.
 * 2. Submit three jobs.
 * 3. Inspect the distinct names.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> pool policy -> workers -> tasks
 * }</pre>
 *
 * Real-world use case: Choose execution capacity for a service.
 *
 * Advantages: Each task gets a separate thread lifetime.
 *
 * Disadvantages: A platform-thread factory can exhaust OS resources under uncontrolled load.
 *
 * Common mistakes: Assuming all factories use a bounded FIFO queue.
 *
 * Interview questions: Does thread-per-task imply that the threads are virtual?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [job-1] dedicated
 * [job-3] dedicated
 * [job-2] dedicated
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P15_ThreadPerTaskExecutorExample {
    public static void main(String[] args) throws Exception {
        // Supply a platform thread factory.
        try (var pool = Executors.newThreadPerTaskExecutor(Thread.ofPlatform().name("job-", 1).factory())) {
            for (int i = 0; i < 3; i++) pool.execute(() -> log("dedicated"));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
