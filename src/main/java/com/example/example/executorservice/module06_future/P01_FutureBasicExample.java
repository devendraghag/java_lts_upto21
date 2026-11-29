package com.example.example.executorservice.module06_future;

import java.util.concurrent.*;

/**
 * Topic: Future Basic
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A Future represents one eventual outcome.
 *
 * Why do we need it?
 * Coordinate an asynchronous lookup.
 *
 * How does it work internally?
 * A successful get publishes the task result to the reader.
 *
 * Step-by-step execution:
 * 1. Submit a lookup.
 * 2. Keep its Future.
 * 3. Read the reply.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> Future -> completion state -> result
 * }</pre>
 *
 * Real-world use case: Coordinate an asynchronous lookup.
 *
 * Advantages: The caller controls when to wait.
 *
 * Disadvantages: Waiting occupies the caller and can delay other work.
 *
 * Common mistakes: Assuming a timeout stops the computation.
 *
 * Interview questions: What controls future basic in this program? Which assumption about
 * execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] accepted
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P01_FutureBasicExample {
    public static void main(String[] args) throws Exception {
        // Submit a lookup.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Future<String> reply = pool.submit(() -> "accepted");
            log(reply.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
