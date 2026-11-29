package com.example.example.executorservice.module03_threadpools;

import java.util.concurrent.*;

/**
 * Topic: Cached Thread Pool Thread Reuse
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Idle cached workers can accept another handoff.
 *
 * Why do we need it?
 * Handle short bursts with an independently enforced admission limit.
 *
 * How does it work internally?
 * A completed Future does not guarantee its worker is already waiting. A SynchronousQueue hands
 * tasks directly to idle platform workers. A failed handoff creates another worker up to
 * Integer.MAX_VALUE. Idle workers normally retire after 60 seconds. The default handler rejects
 * after shutdown.
 *
 * Step-by-step execution:
 * 1. Submit one lookup at a time.
 * 2. Read its worker name.
 * 3. Compare names across submissions.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> pool policy -> workers -> tasks
 * }</pre>
 *
 * Real-world use case: Choose execution capacity for a service.
 *
 * Advantages: An idle worker can immediately accept a new request.
 *
 * Disadvantages: A burst of blocked tasks can create excessive platform threads.
 *
 * Common mistakes: Assuming all factories use a bounded FIFO queue.
 *
 * Interview questions: What controls cached thread pool thread reuse in this program? Which
 * assumption about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] pool-1-thread-1
 * [main] pool-1-thread-1
 * [main] pool-1-thread-1
 * [main] pool-1-thread-1
 * [main] pool-1-thread-1
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P07_CachedThreadPoolThreadReuse {
    public static void main(String[] args) throws Exception {
        // Submit one lookup at a time.
        try (var pool = Executors.newCachedThreadPool()) {
            for (int i = 0; i < 5; i++) log(pool.submit(() -> Thread.currentThread().getName()).get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
