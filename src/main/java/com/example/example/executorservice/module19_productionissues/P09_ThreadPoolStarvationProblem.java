package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Thread Pool Starvation Problem
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A parent holds the last worker while blocking on its child.
 *
 * Why do we need it?
 * Bound the response time of a lookup.
 *
 * How does it work internally?
 * A nonempty queue plus waiting worker stacks identifies the cycle.
 *
 * Step-by-step execution:
 * 1. Queue a child behind its own parent.
 * 2. Observe the parent's timed wait.
 * 3. Cancel the starved child.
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
 * Common mistakes: Restarting a full timeout budget at every downstream step. A parent holds the
 * last worker while blocking on its child. A nonempty queue plus waiting worker stacks identifies
 * the cycle.
 *
 * Compare every worker stack with the queued child jobs. Low CPU plus workers waiting on
 * Futures and runnable children in the same queue indicates a dependency cycle. Schedule
 * continuations after their prerequisites.
 *
 * Interview questions: What controls thread pool starvation problem in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] child starved
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P09_ThreadPoolStarvationProblem {
    public static void main(String[] args) throws Exception {
        // Queue a child behind its own parent.
        try (var pool = Executors.newSingleThreadExecutor()) {
            var parent = pool.submit(() -> {
                var child = pool.submit(() -> "child");
                try { return child.get(30, TimeUnit.MILLISECONDS); }
                catch (TimeoutException starved) { child.cancel(false); return "child starved"; }
            });
            log(parent.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
