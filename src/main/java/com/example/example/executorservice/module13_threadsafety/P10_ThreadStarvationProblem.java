package com.example.example.executorservice.module13_threadsafety;

import java.util.concurrent.*;

/**
 * Topic: Thread Starvation Problem
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A busy sole worker delays unrelated urgent work.
 *
 * Why do we need it?
 * Bound the response time of a lookup.
 *
 * How does it work internally?
 * Queue depth and queue age reveal starvation. Reserve capacity or isolate workloads.
 *
 * Step-by-step execution:
 * 1. Occupy the sole worker.
 * 2. Observe a timed-out urgent job.
 * 3. Free the worker and collect its reply.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task A / Task B -> shared state -> observation
 * }</pre>
 *
 * Real-world use case: Protect shared application state under load.
 *
 * Advantages: A deadline lets the caller recover from missing or slow results.
 *
 * Disadvantages: A waiting deadline alone may leave work consuming capacity.
 *
 * Common mistakes: Restarting a full timeout budget at every downstream step.
 *
 * Interview questions: What controls thread starvation problem in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] urgent task still queued
 * [main] urgent reply
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P10_ThreadStarvationProblem {
    public static void main(String[] args) throws Exception {
        // Occupy the sole worker.
        try (var pool = Executors.newSingleThreadExecutor()) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            var urgent = pool.submit(() -> "urgent reply");
            try { log(urgent.get(25, TimeUnit.MILLISECONDS)); }
            catch (TimeoutException pending) { log("urgent task still queued"); }
            finally { release.countDown(); }
            log(urgent.get());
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
