package com.example.example.executorservice.module07_bulktasks;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Invoke All With Timeout
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Timed invokeAll cancels unfinished tasks before returning their Futures.
 *
 * Why do we need it?
 * Collect independent batch results in input order.
 *
 * How does it work internally?
 * Timed invokeAll cancels unfinished tasks before returning their Futures.
 *
 * Step-by-step execution:
 * 1. Hold a call behind a latch.
 * 2. Invoke the group with a short budget.
 * 3. Inspect cancellation before cleanup.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> group of tasks -> result collector
 * }</pre>
 *
 * Real-world use case: Query multiple replicas or gather batch results.
 *
 * Advantages: One call establishes a group completion boundary.
 *
 * Disadvantages: A slow member can delay access to the returned group.
 *
 * Common mistakes: Assuming each Future succeeded because invokeAll returned.
 *
 * Interview questions: What happens to unfinished work when timed invokeAll returns?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] true
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P03_InvokeAllWithTimeout {
    public static void main(String[] args) throws Exception {
        // Hold a call behind a latch.
        try (var pool = Executors.newFixedThreadPool(2)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            List<Callable<String>> calls = List.of(() -> { await(release); return "slow"; });
            try {
                for (var reply : pool.invokeAll(calls, 25, TimeUnit.MILLISECONDS)) log(reply.isCancelled());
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
