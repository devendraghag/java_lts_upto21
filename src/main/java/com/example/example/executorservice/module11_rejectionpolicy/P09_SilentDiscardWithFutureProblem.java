package com.example.example.executorservice.module11_rejectionpolicy;

import java.util.concurrent.*;

/**
 * Topic: Silent Discard With Future Problem
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A handler that returns normally can lose a FutureTask without completing it.
 *
 * Why do we need it?
 * Diagnose missing work in a best-effort pipeline.
 *
 * How does it work internally?
 * A bounded get exposes the symptom.
 *
 * Step-by-step execution:
 * 1. Occupy worker and queue.
 * 2. Submit a silently dropped job.
 * 3. Time out waiting and cancel its handle.
 *
 * Architecture diagram:
 * <pre>{@code
 * Submitter -> saturated executor -> rejection handler
 * }</pre>
 *
 * Real-world use case: Protect overloaded request handlers.
 *
 * Advantages: A controlled burst exposes exactly which work survives overload.
 *
 * Disadvantages: A discarded FutureTask can leave its caller waiting indefinitely.
 *
 * Common mistakes: Counting a normally returning submit as proof that a job ran.
 *
 * Interview questions: How can submit return a Future that never completes?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] discarded future pending
 * [pool-1-thread-1] queued
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P09_SilentDiscardWithFutureProblem {
    public static void main(String[] args) throws Exception {
        // Occupy worker and queue.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1), new ThreadPoolExecutor.DiscardPolicy())) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            pool.execute(() -> log("queued"));
            var lost = pool.submit(() -> "discarded");
            try { lost.get(20, TimeUnit.MILLISECONDS); }
            catch (TimeoutException expected) { log("discarded future pending"); }
            finally { lost.cancel(false); release.countDown(); }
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
