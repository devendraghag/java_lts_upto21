package com.example.example.executorservice.module04_tasksubmission;

import java.util.concurrent.*;

/**
 * Topic: Submit Runnable With Result
 *
 * Difficulty: Beginner
 *
 * What is it?
 * The supplied constant becomes the result only if the Runnable completes normally.
 *
 * Why do we need it?
 * Dispatch a job and observe its outcome.
 *
 * How does it work internally?
 * The supplied constant becomes the result only if the Runnable completes normally.
 *
 * Step-by-step execution:
 * 1. Provide a Runnable and success value.
 * 2. Wait until the side effect finishes.
 * 3. Read the supplied receipt.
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
 * Interview questions: When does submit(action, receipt) return the receipt through get?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] saved
 * [main] receipt-7
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P04_SubmitRunnableWithResult {
    public static void main(String[] args) throws Exception {
        // Provide a Runnable and success value.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Future<String> result = pool.submit(() -> log("saved"), "receipt-7");
            log(result.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
