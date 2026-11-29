package com.example.example.executorservice.module04_tasksubmission;

import java.util.concurrent.*;

/**
 * Topic: Execute Vs Submit
 *
 * Difficulty: Beginner
 *
 * What is it?
 * execute dispatches without a receipt.
 *
 * Why do we need it?
 * Dispatch a job and observe its outcome.
 *
 * How does it work internally?
 * submit creates a Future that callers can inspect.
 *
 * Step-by-step execution:
 * 1. Dispatch one untracked action.
 * 2. Submit one tracked calculation.
 * 3. Read the tracked outcome.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> execute / submit -> worker -> task
 * }</pre>
 *
 * Real-world use case: Dispatch a job and observe its outcome.
 *
 * Advantages: A Future transfers results and failures to the caller.
 *
 * Disadvantages: Result tracking adds allocation and observation costs.
 *
 * Common mistakes: Ignoring submitted Futures hides failures.
 *
 * Interview questions: What controls execute vs submit in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] dispatch
 * [main] tracked
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P05_ExecuteVsSubmit {
    public static void main(String[] args) throws Exception {
        // Dispatch one untracked action.
        try (var pool = Executors.newFixedThreadPool(2)) {
            pool.execute(() -> log("dispatch"));
            Future<String> receipt = pool.submit(() -> "tracked");
            log(receipt.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
