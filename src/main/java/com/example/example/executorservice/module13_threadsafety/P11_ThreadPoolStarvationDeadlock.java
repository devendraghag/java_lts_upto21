package com.example.example.executorservice.module13_threadsafety;

import java.util.concurrent.*;

/**
 * Topic: Thread Pool Starvation Deadlock
 *
 * Difficulty: Advanced
 *
 * What is it?
 * The parent occupies the only worker and waits for its queued child.
 *
 * Why do we need it?
 * Bound the response time of a lookup.
 *
 * How does it work internally?
 * A timeout breaks this dependency cycle.
 *
 * Step-by-step execution:
 * 1. Let a parent occupy the only worker.
 * 2. Submit a child from the parent.
 * 3. Bound the wait and cancel the queued child.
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
 * Interview questions: How can a one-worker pool deadlock with no application locks?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] child starved
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P11_ThreadPoolStarvationDeadlock {
    public static void main(String[] args) throws Exception {
        // Let a parent occupy the only worker.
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
