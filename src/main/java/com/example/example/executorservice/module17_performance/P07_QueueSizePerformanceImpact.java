package com.example.example.executorservice.module17_performance;

import java.util.concurrent.*;

/**
 * Topic: Queue Size Performance Impact
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Queue wait contributes to response time before service begins.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * A larger backlog under fixed throughput increases latency.
 *
 * Step-by-step execution:
 * 1. Gate the only worker.
 * 2. Timestamp a queued task.
 * 3. Measure submission-to-start delay.
 *
 * Architecture diagram:
 * <pre>{@code
 * Workload -> executor -> sample -> interpretation
 * }</pre>
 *
 * Real-world use case: Tune capacity using measured service behavior.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Interview questions: Why measure queue delay separately from execution time?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] backlog=1
 * [pool-1-thread-1] queue wait ns=24260200
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P07_QueueSizePerformanceImpact {
    public static void main(String[] args) throws Exception {
        // Gate the only worker.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>())) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            long enqueued = System.nanoTime();
            pool.execute(() -> log("queue wait ns=" + (System.nanoTime() - enqueued)));
            log("backlog=" + pool.getQueue().size());
            // Let the blocked task finish so the executor can drain.
            release.countDown();
        }
    }

    private static void await(CountDownLatch gate) {
        try {
            if (!gate.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Gate timed out");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
