package com.example.example.executorservice.module15_forkjoin;

import java.util.concurrent.*;

/**
 * Topic: Fork Join Blocking Problem
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Unmanaged blocking can occupy the only fork/join worker.
 *
 * Why do we need it?
 * Bound the response time of a lookup.
 *
 * How does it work internally?
 * Isolate blocking calls or use managed blocking where appropriate.
 *
 * Step-by-step execution:
 * 1. Occupy the only worker with a wait.
 * 2. Submit CPU work and observe its timeout.
 * 3. Release and collect the answer.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> split -> worker deques -> join -> result
 * }</pre>
 *
 * Real-world use case: Divide CPU work into independent ranges.
 *
 * Advantages: A deadline lets the caller recover from missing or slow results.
 *
 * Disadvantages: A waiting deadline alone may leave work consuming capacity.
 *
 * Common mistakes: Restarting a full timeout budget at every downstream step.
 *
 * Interview questions: How can a blocking lookup delay CPU work in a ForkJoinPool?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] CPU work delayed by blocking
 * [main] 42
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P12_ForkJoinBlockingProblem {
    public static void main(String[] args) throws Exception {
        // Occupy the only worker with a wait.
        try (var pool = new ForkJoinPool(1)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.submit(() -> await(release));
            var cpu = pool.submit(() -> 42);
            try { log(cpu.get(25, TimeUnit.MILLISECONDS)); }
            catch (TimeoutException delayed) { log("CPU work delayed by blocking"); }
            finally { release.countDown(); }
            log(cpu.get());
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
