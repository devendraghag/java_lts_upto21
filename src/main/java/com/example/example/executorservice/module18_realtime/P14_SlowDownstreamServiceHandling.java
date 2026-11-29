package com.example.example.executorservice.module18_realtime;

import java.util.concurrent.*;

/**
 * Topic: Slow Downstream Service Handling
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Model head-of-line blocking with one held worker.
 *
 * Why do we need it?
 * Gate a slow dependency.
 *
 * How does it work internally?
 * A caller deadline makes queue delay visible.
 *
 * Step-by-step execution:
 * 1. Gate a slow dependency.
 * 2. Measure the urgent caller's deadline.
 * 3. Free capacity and observe the queued reply.
 *
 * Architecture diagram:
 * <pre>{@code
 * Slow request -> sole worker -> held gate
 * Urgent request -> queue -> caller timeout
 * }</pre>
 *
 * Real-world use case: Process service requests with explicit resource limits.
 *
 * Advantages: A deadline lets the caller recover from missing or slow results.
 *
 * Disadvantages: A waiting deadline alone may leave work consuming capacity.
 *
 * Common mistakes: Restarting a full timeout budget at every downstream step.
 *
 * A slow call holds the only worker and delays unrelated queued requests. Compare queue wait
 * with service time, shed expired requests and isolate the slow dependency.
 *
 * Interview questions: What controls slow downstream service handling in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] urgent task still queued
 * [main] urgent reply
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P14_SlowDownstreamServiceHandling {
    public static void main(String[] args) throws Exception {
        // Gate a slow dependency.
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
