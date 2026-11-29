package com.example.example.executorservice.module06_future;

import java.util.concurrent.*;

/**
 * Topic: Future Is Cancelled
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Cancellation is terminal.
 *
 * Why do we need it?
 * Withdraw jobs whose results are no longer needed.
 *
 * How does it work internally?
 * get throws CancellationException even when the cancelled wrapper is later executed.
 *
 * Step-by-step execution:
 * 1. Cancel an unstarted wrapper.
 * 2. Dispatch the cancelled wrapper.
 * 3. Inspect its state and get outcome.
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
 * Interview questions: What controls future is cancelled in this program? Which assumption about
 * execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] true
 * [main] cancelled result
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P08_FutureIsCancelledExample {
    public static void main(String[] args) throws Exception {
        // Cancel an unstarted wrapper.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var future = new FutureTask<>(() -> "unused");
            future.cancel(false);
            pool.execute(future);
            log(future.isCancelled());
            try { future.get(); } catch (CancellationException expected) { log("cancelled result"); }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
