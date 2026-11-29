package com.example.example.executorservice.module03_threadpools;

import java.util.concurrent.*;

/**
 * Topic: Fixed Thread Pool Queue Behaviour
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * The OpenJDK fixed factory uses an effectively unbounded FIFO queue.
 *
 * Why do we need it?
 * Process a known finite batch with fixed concurrency.
 *
 * How does it work internally?
 * Pending work can accumulate. The default factory creates platform workers lazily up to n. Busy
 * workers leave tasks in an effectively unbounded LinkedBlockingQueue. Idle workers are reused
 * until shutdown. The default handler rejects after shutdown.
 *
 * Step-by-step execution:
 * 1. Occupy the fixed worker.
 * 2. Offer another job.
 * 3. Inspect the queue before releasing the worker.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> pool policy -> workers -> tasks
 * }</pre>
 *
 * Real-world use case: Choose execution capacity for a service.
 *
 * Advantages: A fixed worker budget limits concurrent work.
 *
 * Disadvantages: A sustained arrival surplus can grow the queue and retained memory.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Interview questions: What risk remains after you limit a fixed pool to one worker?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] waiting=1
 * [pool-1-thread-1] queued task
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P03_FixedThreadPoolQueueBehaviour {
    public static void main(String[] args) throws Exception {
        // Occupy the fixed worker.
        try (var pool = (ThreadPoolExecutor) Executors.newFixedThreadPool(1)) {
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
