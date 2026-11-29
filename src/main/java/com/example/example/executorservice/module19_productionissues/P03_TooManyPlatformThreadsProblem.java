package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Too Many Platform Threads Problem
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Cached-pool handoffs expand the worker count under blocking load.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * Eight submissions safely show growth. Monitor live platform threads and native stack memory.
 *
 * Step-by-step execution:
 * 1. Keep eight platform tasks occupied.
 * 2. Wait until all eight enter.
 * 3. Read the expanded pool size.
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
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started. Cached-pool
 * handoffs expand the worker count under blocking load. Eight submissions safely show growth.
 * Monitor live platform threads and native stack memory.
 *
 * Compare platform-thread count, cached-pool size, process native memory and the number of slow
 * requests. A handoff pool can grow even with queue size zero. Put a limit on admitted work
 * before creating more platform threads.
 *
 * Interview questions: How can you detect platform-thread growth before hitting OS limits?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] workers=8 active~8 queued=0
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P03_TooManyPlatformThreadsProblem {
    public static void main(String[] args) throws Exception {
        // Keep eight platform tasks occupied.
        try (var pool = (ThreadPoolExecutor) Executors.newCachedThreadPool()) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            var started = new CountDownLatch(8);
            for (int i = 0; i < 8; i++) pool.execute(() -> { started.countDown(); await(release); });
            await(started);
            try { status(pool); } finally { release.countDown(); }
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
