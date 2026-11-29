package com.example.example.executorservice.module17_performance;

import java.util.concurrent.*;

/**
 * Topic: Active Thread Monitoring
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Wait until both workers enter their task bodies before sampling active count.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * Wait until both workers enter their task bodies before sampling active count.
 *
 * Step-by-step execution:
 * 1. Wait for both workers to enter.
 * 2. Sample active count.
 * 3. Release the workers.
 *
 * Architecture diagram:
 * <pre>{@code
 * Workload -> executor -> sample -> interpretation
 * }</pre>
 *
 * Real-world use case: Tune capacity using measured service behavior.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Interview questions: What does getActiveCount actually measure?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] active~2
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P09_ActiveThreadMonitoring {
    public static void main(String[] args) throws Exception {
        // Wait for both workers to enter.
        try (var pool = configured()) {
            var entered = new CountDownLatch(2);
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            for (int i = 0; i < 2; i++) pool.execute(() -> { entered.countDown(); await(release); });
            await(entered);
            try { log("active~" + pool.getActiveCount()); } finally { release.countDown(); }
        }
    }

    private static ThreadPoolExecutor configured() {
        return new ThreadPoolExecutor(2, 4, 60, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(3), new ThreadPoolExecutor.AbortPolicy());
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
