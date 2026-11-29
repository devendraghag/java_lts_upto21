package com.example.example.executorservice.module06_future;

import java.util.concurrent.*;

/**
 * Topic: Future Cancel
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * cancel(false) prevents a queued FutureTask from running its body.
 *
 * Why do we need it?
 * Withdraw jobs whose results are no longer needed.
 *
 * How does it work internally?
 * It requests no interruption.
 *
 * Step-by-step execution:
 * 1. Fill the only worker.
 * 2. Cancel the queued Future without interruption.
 * 3. Release the worker.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> Future -> completion state -> result
 * }</pre>
 *
 * Real-world use case: Coordinate an asynchronous lookup.
 *
 * Advantages: Queued FutureTasks can skip their callable bodies.
 *
 * Disadvantages: A task already executing may continue if no interrupt is requested.
 *
 * Common mistakes: Assuming cancellation always removes the queue entry immediately.
 *
 * Interview questions: What does cancel(false) do to a queued FutureTask?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] cancelled=true
 * [main] state=true
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P07_FutureCancelExample {
    public static void main(String[] args) throws Exception {
        // Fill the only worker.
        try (var pool = Executors.newSingleThreadExecutor()) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            var pending = pool.submit(() -> log("should never run"));
            try {
                log("cancelled=" + pending.cancel(false));
                log("state=" + pending.isCancelled());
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
