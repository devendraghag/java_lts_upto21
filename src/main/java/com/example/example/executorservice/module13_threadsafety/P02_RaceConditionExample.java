package com.example.example.executorservice.module13_threadsafety;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Race Condition
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Both workers read zero before either writes.
 *
 * Why do we need it?
 * Collect independent batch results in input order.
 *
 * How does it work internally?
 * Locking only the write still loses one increment. Protect the entire operation.
 *
 * Step-by-step execution:
 * 1. Make both tasks read the old value.
 * 2. Release both at a barrier.
 * 3. Observe the lost increment.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task A / Task B -> shared state -> observation
 * }</pre>
 *
 * Real-world use case: Protect shared application state under load.
 *
 * Advantages: One call establishes a group completion boundary.
 *
 * Disadvantages: A slow member can delay access to the returned group.
 *
 * Common mistakes: Assuming each Future succeeded because invokeAll returned.
 *
 * Interview questions: Why does synchronizing only the write lose increments?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] two increments produced 1
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P02_RaceConditionExample {
    public static void main(String[] args) throws Exception {
        // Make both tasks read the old value.
        try (var pool = Executors.newFixedThreadPool(2)) {
            int[] count = {0};
            // Force both reads to happen before either worker writes.
            var bothRead = new CyclicBarrier(2);
            Callable<Void> increment = () -> {
                int snapshot = count[0];
                bothRead.await(2, TimeUnit.SECONDS);
                synchronized (count) { count[0] = snapshot + 1; }
                return null;
            };
            for (var result : pool.invokeAll(List.of(increment, increment))) result.get();
            log("two increments produced " + count[0]);
        }
    }


    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
