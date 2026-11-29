package com.example.example.executorservice.module17_performance;

import java.util.Arrays;
import java.util.concurrent.*;

/**
 * Topic: Memory Consumption Concept
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Each waiting lambda retains its captured array.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * Payload bytes exclude object headers, tasks, stacks and queue nodes.
 *
 * Step-by-step execution:
 * 1. Queue jobs that capture known byte arrays.
 * 2. Count them before release.
 * 3. Estimate retained payload bytes.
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
 * Interview questions: Why can queued tasks retain much more heap than the queue nodes?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] queued payload bytes=16384
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P13_MemoryConsumptionConcept {
    public static void main(String[] args) throws Exception {
        // Queue jobs that capture known byte arrays.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>())) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            try {
                for (int i = 0; i < 16; i++) {
                    byte[] payload = new byte[1024];
                    pool.execute(() -> Arrays.fill(payload, (byte) 1));
                }
                log("queued payload bytes=" + pool.getQueue().size() * 1024);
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
