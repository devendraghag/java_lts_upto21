package com.example.example.executorservice.module09_threadpoolexecutor;

import java.util.concurrent.*;

/**
 * Topic: Dynamic Thread Creation
 *
 * Difficulty: Advanced
 *
 * What is it?
 * ThreadPoolExecutor first starts core workers, then attempts a queue offer, then grows beyond
 * core only when the offer fails.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * ThreadPoolExecutor first starts core workers, then attempts a queue offer, then grows beyond
 * core only when the offer fails.
 *
 * Step-by-step execution:
 * 1. Submit while earlier tasks stay gated.
 * 2. Trace growth above core.
 * 3. Release the accepted tasks.
 *
 * Architecture diagram:
 * <pre>{@code
 * Submit -> core -> queue -> extra worker -> rejection
 * }</pre>
 *
 * Real-world use case: Limit concurrent and waiting orders.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Interview questions: What controls dynamic thread creation in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run (excerpt):
 * <pre>
 * [main] accepted 1
 * [main] workers=1 active~1 queued=0
 * [main] accepted 2
 * [main] workers=2 active~2 queued=0
 * ... (intermediate lines omitted) ...
 * [pool-1-thread-1] completed 4
 * [pool-1-thread-1] completed 5
 * [pool-1-thread-2] completed 2
 * [pool-1-thread-4] completed 7
 * [pool-1-thread-3] completed 6
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P08_DynamicThreadCreation {
    public static void main(String[] args) throws Exception {
        // Submit while earlier tasks stay gated.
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
