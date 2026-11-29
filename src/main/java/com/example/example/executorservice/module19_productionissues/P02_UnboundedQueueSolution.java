package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Unbounded Queue Solution
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Bound the queue and signal excess work.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * Monitor rejection counts as well as heap occupancy.
 *
 * Step-by-step execution:
 * 1. Limit both worker and queue capacity.
 * 2. Submit excess work.
 * 3. Observe an explicit overload failure.
 *
 * Architecture diagram:
 * <pre>{@code
 * Small workload -> constrained resource -> symptom -> diagnosis
 * }</pre>
 *
 * Real-world use case: Diagnose service stalls using bounded reproductions.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started. Bound the
 * queue and signal excess work. Monitor rejection counts as well as heap occupancy.
 *
 * Watch queue length and oldest queued age while completed-task rate stalls. A heap histogram
 * can identify request payloads retained by queued Runnables. Bound admission and decide how
 * excess jobs are reported.
 *
 * Interview questions: What controls unbounded queue solution in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] caller sees rejection
 * [main] submission returned
 * [pool-1-thread-1] old queued job
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P02_UnboundedQueueSolution {
    public static void main(String[] args) throws Exception {
        // Limit both worker and queue capacity.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1), new ThreadPoolExecutor.AbortPolicy())) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            try {
                pool.execute(() -> log("old queued job"));
                try { pool.execute(() -> log("new job")); }
                catch (RejectedExecutionException full) { log("caller sees rejection"); }
                log("submission returned");
            } finally { release.countDown(); }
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
