package com.example.example.executorservice.module13_threadsafety;

import java.util.concurrent.*;

/**
 * Topic: Thread Safe Collection
 *
 * Difficulty: Advanced
 *
 * What is it?
 * CopyOnWriteArrayList copies the backing array on each change.
 *
 * Why do we need it?
 * Drain in-flight service work at application stop.
 *
 * How does it work internally?
 * It suits read-heavy workloads with infrequent updates.
 *
 * Step-by-step execution:
 * 1. Add an event from each task.
 * 2. Wait for the writers.
 * 3. Count the retained entries.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task A / Task B -> shared state -> observation
 * }</pre>
 *
 * Real-world use case: Protect shared application state under load.
 *
 * Advantages: Lifecycle signals distinguish closed admission from complete termination.
 *
 * Disadvantages: Uncooperative tasks can outlive a shutdown request.
 *
 * Common mistakes: Closing clients while accepted tasks still need them.
 *
 * Interview questions: What controls thread safe collection in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] count=100
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P07_ThreadSafeCollectionExample {
    public static void main(String[] args) throws Exception {
        // Add an event from each task.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var events = new CopyOnWriteArrayList<String>();
            for (int i = 0; i < 100; i++) pool.execute(() -> { events.add("event"); });
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) throw new IllegalStateException("workers still active");
            log("count=" + events.size());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
