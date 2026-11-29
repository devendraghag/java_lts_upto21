package com.example.example.executorservice.module09_threadpoolexecutor;

import java.util.concurrent.*;

/**
 * Topic: Complete Custom Thread Pool
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Tasks 1 and 2 get core workers, 3 through 5 wait, 6 and 7 get extra workers and 8 is rejected.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * Queue-first expansion avoids adding threads while buffering succeeds.
 *
 * Step-by-step execution:
 * 1. Submit eight tasks with completion gated.
 * 2. Print admission and pool state each time.
 * 3. Open the gate so every accepted task finishes.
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
 * Interview questions: What controls complete custom thread pool in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] accepted 1
 * [main] workers=1 active~1 queued=0
 * [main] accepted 2
 * [main] workers=2 active~2 queued=0
 * [main] accepted 3
 * [main] workers=2 active~2 queued=1
 * [main] accepted 4
 * [main] workers=2 active~2 queued=2
 * [main] accepted 5
 * [main] workers=2 active~2 queued=3
 * [main] accepted 6
 * [main] workers=3 active~3 queued=3
 * [main] accepted 7
 * [main] workers=4 active~4 queued=3
 * [main] rejected 8
 * [main] workers=4 active~4 queued=3
 * [pool-1-thread-3] completed 6
 * [pool-1-thread-2] completed 2
 * [pool-1-thread-2] completed 4
 * [pool-1-thread-2] completed 5
 * [pool-1-thread-1] completed 1
 * [pool-1-thread-3] completed 3
 * [pool-1-thread-4] completed 7
 * </pre>
 * Admission decisions and the seven-slot limit are deterministic. Completion order after release varies.
 */
public class P15_CompleteCustomThreadPool {
    public static void main(String[] args) throws Exception {
        // Submit eight tasks with completion gated.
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
