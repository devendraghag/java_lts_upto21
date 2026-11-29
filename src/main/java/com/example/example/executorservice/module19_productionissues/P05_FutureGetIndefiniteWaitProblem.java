package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Future Get Indefinite Wait Problem
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A plain get cannot return a result while its producer is gated.
 *
 * Why do we need it?
 * Bound the response time of a lookup.
 *
 * How does it work internally?
 * An external observer bounds the demonstration. Inspect stacks for Future.get.
 *
 * Step-by-step execution:
 * 1. Wait on a gated result from a second task.
 * 2. Use a timed external observer.
 * 3. Release the gate to end the reproduction.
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
 * Common mistakes: Restarting a full timeout budget at every downstream step. A plain get cannot
 * return a result while its producer is gated. An external observer bounds the demonstration.
 * Inspect stacks for Future.get.
 *
 * Capture the caller stack in Future.get and trace the producer using a job ID. Record a
 * submission deadline and observe whether time is spent queued, blocked on I/O or computing.
 * Apply the remaining budget at every wait.
 *
 * Interview questions: How can you diagnose an indefinitely waiting Future.get?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] observer: waiter cannot finish
 * [main] ready
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P05_FutureGetIndefiniteWaitProblem {
    public static void main(String[] args) throws Exception {
        // Wait on a gated result from a second task.
        try (var pool = Executors.newFixedThreadPool(2)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            var task = pool.submit(() -> { await(release); return "ready"; });
            var waiting = new CountDownLatch(1);
            var waiter = pool.submit(() -> { waiting.countDown(); return task.get(); });
            await(waiting);
            try { log(waiter.get(25, TimeUnit.MILLISECONDS)); }
            catch (TimeoutException stuck) { log("observer: waiter cannot finish"); }
            finally { release.countDown(); }
            log(waiter.get());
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
