package com.example.example.executorservice.module10_blockingqueue;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Thread Pool Queue Comparison
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * The same worker limits produce different admission decisions with buffering, direct handoff or
 * an unbounded FIFO.
 *
 * Why do we need it?
 * Transfer a job directly to an available consumer.
 *
 * How does it work internally?
 * The same worker limits produce different admission decisions with buffering, direct handoff or
 * an unbounded FIFO.
 *
 * Step-by-step execution:
 * 1. Run the same burst with three queue policies.
 * 2. Inspect acceptance and expansion.
 * 3. Compare the resulting backlogs.
 *
 * Architecture diagram:
 * <pre>{@code
 * Producer -> queue -> consumer
 * }</pre>
 *
 * Real-world use case: Buffer work between stages of a pipeline.
 *
 * Advantages: No application backlog is retained in the handoff queue.
 *
 * Disadvantages: A producer needs a paired consumer or an alternative admission policy.
 *
 * Common mistakes: Interpreting zero queue size as zero load.
 *
 * Interview questions: What controls thread pool queue comparison in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run (excerpt):
 * <pre>
 * [main] ArrayBlockingQueue
 * [main] accepted 1
 * [main] workers=1 active~1 queued=0
 * [main] accepted 2
 * ... (intermediate lines omitted) ...
 * [main] workers=2 active~2 queued=0
 * [main] rejected 8
 * [main] workers=2 active~2 queued=0
 * [pool-3-thread-1] completed 1
 * [pool-3-thread-2] completed 2
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P12_ThreadPoolQueueComparison {
    public static void main(String[] args) throws Exception {
        // Run the same burst with three queue policies.
        for (BlockingQueue<Runnable> queue : List.<BlockingQueue<Runnable>>of(
                new ArrayBlockingQueue<>(1), new LinkedBlockingQueue<>(), new SynchronousQueue<>())) {
            log(queue.getClass().getSimpleName());
            try (var pool = new ThreadPoolExecutor(1, 2, 1, TimeUnit.SECONDS, queue)) {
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
    }

    private static void status(ThreadPoolExecutor pool) {
        log("workers=" + pool.getPoolSize() + " active~" + pool.getActiveCount()
                + " queued=" + pool.getQueue().size());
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
