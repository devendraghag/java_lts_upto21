package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Missing Shutdown Problem
 *
 * Difficulty: Advanced
 *
 * What is it?
 * An idle platform pool keeps its live workers.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * Check executor ownership when a JVM fails to exit. Scope cleanup ends this experiment.
 *
 * Step-by-step execution:
 * 1. Finish one task.
 * 2. Check termination before closing the pool.
 * 3. Let scoped cleanup release its worker.
 *
 * Architecture diagram:
 * <pre>{@code
 * Small workload -> constrained resource -> symptom -> diagnosis
 * }</pre>
 *
 * Real-world use case: Diagnose service stalls using bounded reproductions.
 *
 * Advantages: Lifecycle signals distinguish closed admission from complete termination.
 *
 * Disadvantages: Uncooperative tasks can outlive a shutdown request.
 *
 * Common mistakes: Closing clients while accepted tasks still need them. An idle platform pool
 * keeps its live workers. Check executor ownership when a JVM fails to exit. Scope cleanup ends
 * this experiment.
 *
 * Look for non-daemon workers parked in queue.take after the last request. Check isShutdown and
 * the service owner's lifecycle callbacks. Stop producers, close admission and verify bounded
 * termination.
 *
 * Interview questions: What controls missing shutdown problem in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] finished task
 * [main] terminated without shutdown=false
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P07_MissingShutdownProblem {
    public static void main(String[] args) throws Exception {
        // Finish one task.
        try (var pool = Executors.newSingleThreadExecutor()) {
            pool.submit(() -> log("finished task")).get();
            log("terminated without shutdown=" + pool.awaitTermination(25, TimeUnit.MILLISECONDS));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
