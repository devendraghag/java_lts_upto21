package com.example.example.executorservice.module04_tasksubmission;

import java.util.concurrent.*;

/**
 * Topic: Submit Runnable
 *
 * Difficulty: Beginner
 *
 * What is it?
 * A submitted Runnable has a completion handle.
 *
 * Why do we need it?
 * Dispatch a job and observe its outcome.
 *
 * How does it work internally?
 * Its successful result defaults to null.
 *
 * Step-by-step execution:
 * 1. Submit a void action.
 * 2. Wait on its completion handle.
 * 3. Print the default result.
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
 * Interview questions: What does get return for a successfully submitted plain Runnable?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] sent
 * [main] result=null
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P02_SubmitRunnableExample {
    public static void main(String[] args) throws Exception {
        // Submit a void action.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Future<?> result = pool.submit(() -> { log("sent"); });
            log("result=" + result.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
