package com.example.example.executorservice.module20_interview;

import java.util.concurrent.*;

/**
 * Topic: Detect Thread Starvation
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A timed-out probe, one occupied worker and queued runnable work are evidence of starvation.
 *
 * Why do we need it?
 * Detect a queued job starved of worker time.
 *
 * How does it work internally?
 * A timed-out probe, one occupied worker and queued runnable work are evidence of starvation.
 *
 * Step-by-step execution:
 * 1. Occupy the only worker.
 * 2. Observe timeout and pool metrics.
 * 3. Release the worker and check recovery.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: sample queue age and correlate it with worker stack traces.
 *
 * Advantages: A deadline lets the caller recover from missing or slow results.
 *
 * Disadvantages: A waiting deadline alone may leave work consuming capacity.
 *
 * Common mistakes: Restarting a full timeout budget at every downstream step.
 *
 * Interview questions: Detect a queued job starved of worker time. Follow-up: What other
 * observations distinguish slow work from a dependency cycle?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] workers=1 active~1 queued=1
 * [main] urgent task still queued
 * [main] urgent reply
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P19_DetectThreadStarvation {
    public static void main(String[] args) throws Exception {
        // Occupy the only worker.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>())) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            var urgent = pool.submit(() -> "urgent reply");
            try { log(urgent.get(25, TimeUnit.MILLISECONDS)); }
            catch (TimeoutException pending) { status(pool); log("urgent task still queued"); }
            finally { release.countDown(); }
            log(urgent.get());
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
