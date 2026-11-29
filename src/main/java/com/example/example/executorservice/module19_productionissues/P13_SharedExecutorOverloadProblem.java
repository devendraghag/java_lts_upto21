package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Shared Executor Overload Problem
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A slow background dependency occupies shared capacity and delays unrelated critical traffic.
 *
 * Why do we need it?
 * Bound the response time of a lookup.
 *
 * How does it work internally?
 * Compare queue age per workload.
 *
 * Step-by-step execution:
 * 1. Hold shared worker capacity.
 * 2. Submit urgent work.
 * 3. Observe deadline failure and recovery.
 *
 * Architecture diagram:
 * <pre>{@code
 * Small workload -> constrained resource -> symptom -> diagnosis
 * }</pre>
 *
 * Real-world use case: Diagnose service stalls using bounded reproductions.
 *
 * Advantages: A deadline lets the caller recover from missing or slow results.
 *
 * Disadvantages: A waiting deadline alone may leave work consuming capacity.
 *
 * Common mistakes: Restarting a full timeout budget at every downstream step. A slow background
 * dependency occupies shared capacity and delays unrelated critical traffic. Compare queue age per
 * workload.
 *
 * Measure per-workload queue latency. A slow dependency can consume all workers while unrelated
 * jobs wait. Reserve separate worker budgets for critical and background requests and also
 * check shared downstream capacity.
 *
 * Interview questions: What controls shared executor overload problem in this program? Which part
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
public class P13_SharedExecutorOverloadProblem {
    public static void main(String[] args) throws Exception {
        // Hold shared worker capacity.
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
