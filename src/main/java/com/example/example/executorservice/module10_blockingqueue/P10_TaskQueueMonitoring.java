package com.example.example.executorservice.module10_blockingqueue;

import java.util.concurrent.*;

/**
 * Topic: Task Queue Monitoring
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Sample the queue while the only worker is occupied.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * Queue size excludes running tasks.
 *
 * Step-by-step execution:
 * 1. Occupy the sole worker.
 * 2. Submit a second task.
 * 3. Inspect waiting count before release.
 *
 * Architecture diagram:
 * <pre>{@code
 * Producer -> queue -> consumer
 * }</pre>
 *
 * Real-world use case: Buffer work between stages of a pipeline.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Interview questions: What controls task queue monitoring in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] waiting=1
 * [pool-1-thread-1] queued task
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P10_TaskQueueMonitoring {
    public static void main(String[] args) throws Exception {
        // Occupy the sole worker.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>())) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            try {
                pool.execute(() -> log("queued task"));
                log("waiting=" + pool.getQueue().size());
            } finally {
                // Let the blocked task finish so the executor can drain.
                release.countDown();
            }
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
