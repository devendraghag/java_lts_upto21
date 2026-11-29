package com.example.example.executorservice.module02_architecture;

import java.util.concurrent.*;

/**
 * Topic: Internal Task Queue
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * The first submission owns the sole worker.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * The second stays in the BlockingQueue until release.
 *
 * Step-by-step execution:
 * 1. Occupy the only worker.
 * 2. Queue a second job and inspect the backlog.
 * 3. Release the first task.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> executor -> Worker -> task
 * }</pre>
 *
 * Real-world use case: Trace which component owns thread creation.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Interview questions: Where is a second task stored while the sole worker is busy?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] waiting=1
 * [pool-1-thread-1] queued task
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P11_InternalTaskQueueExample {
    public static void main(String[] args) throws Exception {
        // Occupy the only worker.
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
