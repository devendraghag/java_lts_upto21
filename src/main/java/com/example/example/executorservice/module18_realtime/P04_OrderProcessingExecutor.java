package com.example.example.executorservice.module18_realtime;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Order Processing Executor
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A worker preserves validate-before-persist within one order.
 *
 * Why do we need it?
 * Dispatch one task per order.
 *
 * How does it work internally?
 * Separate orders can progress concurrently.
 *
 * Step-by-step execution:
 * 1. Dispatch one task per order.
 * 2. Validate before persisting each order.
 * 3. Observe the interleaving across orders.
 *
 * Architecture diagram:
 * <pre>{@code
 * Order intake -> worker per active order -> validate -> persist
 * }</pre>
 *
 * Real-world use case: Process service requests with explicit resource limits.
 *
 * Advantages: Independent operations can overlap.
 *
 * Disadvantages: In-process tasks depend on application lifetime.
 *
 * Common mistakes: Creating a platform pool for every request.
 *
 * Validation precedes persistence for each order. Different orders can overlap within the
 * worker budget. Use a storage deadline and record which order failed before retrying.
 *
 * Interview questions: What controls order processing executor in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] validate 101
 * [pool-1-thread-2] validate 102
 * [pool-1-thread-2] persist 102
 * [pool-1-thread-2] validate 103
 * [pool-1-thread-1] persist 101
 * [pool-1-thread-2] persist 103
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P04_OrderProcessingExecutor {
    public static void main(String[] args) throws Exception {
        // Dispatch one task per order.
        try (var pool = Executors.newFixedThreadPool(2)) {
            for (int id : List.of(101, 102, 103)) pool.execute(() -> {
                log("validate " + id);
                log(io("persist " + id));
            });
        }
    }

    // Stand-in for a blocking downstream call. No network access is needed.
    private static String io(String result) {
        try {
            Thread.sleep(20);
            return result;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new CancellationException("Call interrupted");
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
