package com.example.example.executorservice.module02_architecture;

import java.util.concurrent.*;

/**
 * Topic: Worker Thread Reuse
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Object identity confirms that one live worker ran both calls.
 *
 * Why do we need it?
 * Trace which component owns thread creation.
 *
 * How does it work internally?
 * A worker that dies can be replaced.
 *
 * Step-by-step execution:
 * 1. Retrieve the current Thread from two sequential calls.
 * 2. Compare the returned references.
 * 3. Print the identity check.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> executor -> Worker -> task
 * }</pre>
 *
 * Real-world use case: Trace which component owns thread creation.
 *
 * Advantages: Public hooks and metrics expose pool behavior.
 *
 * Disadvantages: Runtime classes may differ across JDKs.
 *
 * Common mistakes: Casting every factory result to ThreadPoolExecutor can fail.
 *
 * Interview questions: What controls worker thread reuse in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] same worker=true
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P10_WorkerThreadReuseExample {
    public static void main(String[] args) throws Exception {
        // Retrieve the current Thread from two sequential calls.
        try (var pool = Executors.newSingleThreadExecutor()) {
            var first = pool.submit(Thread::currentThread).get();
            var second = pool.submit(Thread::currentThread).get();
            log("same worker=" + (first == second));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
