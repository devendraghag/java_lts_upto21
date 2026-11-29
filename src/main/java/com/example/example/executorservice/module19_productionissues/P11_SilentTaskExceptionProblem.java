package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Silent Task Exception Problem
 *
 * Difficulty: Advanced
 *
 * What is it?
 * The ignored exception stays inside FutureTask.
 *
 * Why do we need it?
 * Diagnose service stalls using bounded reproductions.
 *
 * How does it work internally?
 * A healthy worker and a completed Future can coexist with lost business work.
 *
 * Step-by-step execution:
 * 1. Fail a submitted job without getting its result.
 * 2. Run a healthy probe on the same worker.
 * 3. Check the failed handle's done flag.
 *
 * Architecture diagram:
 * <pre>{@code
 * Small workload -> constrained resource -> symptom -> diagnosis
 * }</pre>
 *
 * Real-world use case: Diagnose service stalls using bounded reproductions.
 *
 * Advantages: Controlled experiments isolate a causal mechanism.
 *
 * Disadvantages: Small loads illustrate mechanisms rather than production scale.
 *
 * Common mistakes: Increasing capacity without measuring the bottleneck. The ignored exception
 * stays inside FutureTask. A healthy worker and a completed Future can coexist with lost business
 * work.
 *
 * Track accepted, succeeded and failed jobs separately. Inspect the failed Future's cause.
 * Normal worker liveness and a completed-task counter include exceptional completions. Give
 * each submitted outcome an owner.
 *
 * Interview questions: Why can a healthy worker hide a failed business operation?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] worker still healthy
 * [main] failed task done=true
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P11_SilentTaskExceptionProblem {
    public static void main(String[] args) throws Exception {
        // Fail a submitted job without getting its result.
        try (var pool = Executors.newSingleThreadExecutor()) {
            var unobserved = pool.submit(() -> { throw new IllegalStateException("lost update"); });
            pool.submit(() -> log("worker still healthy")).get();
            log("failed task done=" + unobserved.isDone());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
