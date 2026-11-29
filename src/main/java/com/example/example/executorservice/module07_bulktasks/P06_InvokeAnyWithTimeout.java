package com.example.example.executorservice.module07_bulktasks;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Invoke Any With Timeout
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A deadline bounds the entire race.
 *
 * Why do we need it?
 * Bound the response time of a lookup.
 *
 * How does it work internally?
 * If no result succeeds in time the caller sees TimeoutException.
 *
 * Step-by-step execution:
 * 1. Block the only candidate.
 * 2. Expire the group deadline.
 * 3. Observe the timeout and release the gate.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> group of tasks -> result collector
 * }</pre>
 *
 * Real-world use case: Query multiple replicas or gather batch results.
 *
 * Advantages: A deadline lets the caller recover from missing or slow results.
 *
 * Disadvantages: A waiting deadline alone may leave work consuming capacity.
 *
 * Common mistakes: Restarting a full timeout budget at every downstream step.
 *
 * Interview questions: What controls invoke any with timeout in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] no answer before deadline
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P06_InvokeAnyWithTimeout {
    public static void main(String[] args) throws Exception {
        // Block the only candidate.
        try (var pool = Executors.newFixedThreadPool(2)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            List<Callable<String>> calls = List.of(() -> { await(release); return "slow"; });
            try { log(pool.invokeAny(calls, 25, TimeUnit.MILLISECONDS)); }
            catch (TimeoutException expired) { log("no answer before deadline"); }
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
