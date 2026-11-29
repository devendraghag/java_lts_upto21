package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Separate Executor Bulkhead Solution
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Separate pools reserve worker capacity for the critical path.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * Measure both budgets under realistic mixed traffic.
 *
 * Step-by-step execution:
 * 1. Hold background workers separately.
 * 2. Complete the critical request.
 * 3. Release the slow service.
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
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started. Separate
 * pools reserve worker capacity for the critical path. Measure both budgets under realistic mixed
 * traffic.
 *
 * Measure per-workload queue latency. A slow dependency can consume all workers while unrelated
 * jobs wait. Reserve separate worker budgets for critical and background requests and also
 * check shared downstream capacity.
 *
 * Interview questions: What controls separate executor bulkhead solution in this program? Which
 * part would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] critical reply
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P14_SeparateExecutorBulkheadSolution {
    public static void main(String[] args) throws Exception {
        // Hold background workers separately.
        try (var slow = Executors.newSingleThreadExecutor();
             var fast = Executors.newSingleThreadExecutor()) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            slow.execute(() -> await(release));
            try { log(fast.submit(() -> "critical reply").get(2, TimeUnit.SECONDS)); }
            finally { release.countDown(); }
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
