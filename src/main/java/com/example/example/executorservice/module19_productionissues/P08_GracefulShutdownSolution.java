package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Graceful Shutdown Solution
 *
 * Difficulty: Advanced
 *
 * What is it?
 * The service owner drains work and escalates to interruption after its budget.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * Report never-started jobs.
 *
 * Step-by-step execution:
 * 1. Close admission.
 * 2. Wait for a bounded grace period.
 * 3. Interrupt outstanding work if necessary.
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
 * Common mistakes: Closing clients while accepted tasks still need them. The service owner drains
 * work and escalates to interruption after its budget. Report never-started jobs.
 *
 * Look for non-daemon workers parked in queue.take after the last request. Check isShutdown and
 * the service owner's lifecycle callbacks. Stop producers, close admission and verify bounded
 * termination.
 *
 * Interview questions: What controls graceful shutdown solution in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] persisted
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P08_GracefulShutdownSolution {
    public static void main(String[] args) throws Exception {
        // Close admission.
        try (var pool = Executors.newFixedThreadPool(2)) {
            pool.execute(() -> log(io("persisted")));
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            try {
                if (!pool.awaitTermination(1, TimeUnit.SECONDS)) {
                    log("returned tasks=" + pool.shutdownNow().size());
                    log("stopped=" + pool.awaitTermination(1, TimeUnit.SECONDS));
                }
            } catch (InterruptedException stopped) {
                pool.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    // Stand-in for a blocking downstream call. No network access is needed.
    private static String io(String result) {
        try {
            Thread.sleep(20);
            return result;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new CancellationException("Call interrupted");
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
