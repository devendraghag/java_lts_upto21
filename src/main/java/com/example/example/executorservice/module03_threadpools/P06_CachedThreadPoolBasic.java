package com.example.example.executorservice.module03_threadpools;

import java.util.concurrent.*;

/**
 * Topic: Cached Thread Pool Basic
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Cached pools hand off work through a SynchronousQueue.
 *
 * Why do we need it?
 * Handle short bursts with an independently enforced admission limit.
 *
 * How does it work internally?
 * If no worker accepts the handoff the pool can create another thread. A SynchronousQueue hands
 * tasks directly to idle platform workers. A failed handoff creates another worker up to
 * Integer.MAX_VALUE. Idle workers normally retire after 60 seconds. The default handler rejects
 * after shutdown.
 *
 * Step-by-step execution:
 * 1. Submit four blocking jobs.
 * 2. Let the pool hand off or create workers.
 * 3. Read the names after each simulated wait.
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
 * Interview questions: Why can a cached pool grow rapidly during a service outage?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] reply
 * [pool-1-thread-4] reply
 * [pool-1-thread-2] reply
 * [pool-1-thread-3] reply
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P06_CachedThreadPoolBasic {
    public static void main(String[] args) throws Exception {
        // Submit four blocking jobs.
        try (var pool = Executors.newCachedThreadPool()) {
            for (int i = 0; i < 4; i++) pool.execute(() -> log(io("reply")));
        }
    }

    // Stand-in for a blocking downstream call. No network access is needed.
    private static String io(String result) {
        try {
            Thread.sleep(20);
            return result;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new CancellationException("Call interrupted");
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
