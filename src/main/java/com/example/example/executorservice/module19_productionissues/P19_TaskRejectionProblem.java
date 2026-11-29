package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Task Rejection Problem
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A full queue with no worker capacity rejects the next task.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * Surface the failure at the request boundary.
 *
 * Step-by-step execution:
 * 1. Fill a bounded queue and its worker.
 * 2. Attempt a new task.
 * 3. Observe rejection at submission.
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
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started. A full
 * queue with no worker capacity rejects the next task. Surface the failure at the request
 * boundary.
 *
 * Count rejections at submission, separate saturation from shutdown, and inspect caller latency
 * under backpressure. Give overload a visible business response. Reserve durable storage for
 * jobs that must survive a crash.
 *
 * Interview questions: Where should overload rejection be handled?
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
public class P19_TaskRejectionProblem {
    public static void main(String[] args) throws Exception {
        // Fill a bounded queue and its worker.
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
