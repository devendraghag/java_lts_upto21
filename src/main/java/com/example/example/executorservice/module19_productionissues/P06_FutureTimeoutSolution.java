package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Future Timeout Solution
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Use a caller deadline and decide whether to cancel, retry or degrade.
 *
 * Why do we need it?
 * Bound the response time of a lookup.
 *
 * How does it work internally?
 * A timeout alone leaves the task running.
 *
 * Step-by-step execution:
 * 1. Bound the caller's wait.
 * 2. Catch expiration.
 * 3. Release the original task and verify its independent completion.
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
 * Common mistakes: Restarting a full timeout budget at every downstream step. Use a caller
 * deadline and decide whether to cancel, retry or degrade. A timeout alone leaves the task
 * running.
 *
 * Capture the caller stack in Future.get and trace the producer using a job ID. Record a
 * submission deadline and observe whether time is spent queued, blocked on I/O or computing.
 * Apply the remaining budget at every wait.
 *
 * Interview questions: What controls future timeout solution in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] deadline expired
 * [main] ready
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P06_FutureTimeoutSolution {
    public static void main(String[] args) throws Exception {
        // Bound the caller's wait.
        try (var pool = Executors.newFixedThreadPool(2)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            var task = pool.submit(() -> { await(release); return "ready"; });
            try { log(task.get(25, TimeUnit.MILLISECONDS)); }
            catch (TimeoutException expired) { log("deadline expired"); }
            finally { release.countDown(); }
            log(task.get());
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
