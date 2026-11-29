package com.example.example.executorservice.module17_performance;

import java.util.concurrent.*;

/**
 * Topic: Thread Pool Saturation Monitoring
 *
 * Difficulty: Advanced
 *
 * What is it?
 * When queue space reaches zero and maximum workers are occupied, further offers reach the
 * rejection handler.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * When queue space reaches zero and maximum workers are occupied, further offers reach the
 * rejection handler.
 *
 * Step-by-step execution:
 * 1. Fill workers and queue.
 * 2. Read available queue slots after each submission.
 * 3. Observe the saturated rejection.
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
 * Interview questions: What controls thread pool saturation monitoring in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run (excerpt):
 * <pre>
 * [main] accepted 1
 * [main] workers=1 active~1 queued=0
 * [main] free slots=3
 * [main] accepted 2
 * ... (intermediate lines omitted) ...
 * [pool-1-thread-1] completed 1
 * [pool-1-thread-1] completed 5
 * [pool-1-thread-2] completed 4
 * [pool-1-thread-3] completed 6
 * [pool-1-thread-4] completed 7
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P12_ThreadPoolSaturationMonitoring {
    public static void main(String[] args) throws Exception {
        // Fill workers and queue.
        try (var pool = configured()) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            try {
                for (int id = 1; id <= 8; id++) {
                    int task = id;
                    try {
                        pool.execute(() -> { await(release); log("completed " + task); });
                        log("accepted " + task);
                    } catch (RejectedExecutionException full) {
                        log("rejected " + task);
                    }
                    status(pool);
                    log("free slots=" + pool.getQueue().remainingCapacity());
                }
            } finally {
                // Let the blocked task finish so the executor can drain.
                release.countDown();
            }
        }
    }

    private static void status(ThreadPoolExecutor pool) {
        log("workers=" + pool.getPoolSize() + " active~" + pool.getActiveCount()
                + " queued=" + pool.getQueue().size());
    }

    private static ThreadPoolExecutor configured() {
        return new ThreadPoolExecutor(2, 4, 60, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(3), new ThreadPoolExecutor.AbortPolicy());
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
