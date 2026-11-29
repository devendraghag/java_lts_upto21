package com.example.example.executorservice.module06_future;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.*;

/**
 * Topic: Multiple Future Results
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Keeping Futures in a list lets the caller read in submission order.
 *
 * Why do we need it?
 * Coordinate an asynchronous lookup.
 *
 * How does it work internally?
 * Keeping Futures in a list lets the caller read in submission order.
 *
 * Step-by-step execution:
 * 1. Submit three square calculations.
 * 2. Keep their handles in input order.
 * 3. Read each result.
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
 * Interview questions: What controls multiple future results in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 1
 * [main] 4
 * [main] 9
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P14_MultipleFutureResults {
    public static void main(String[] args) throws Exception {
        // Submit three square calculations.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var answers = new ArrayList<Future<Integer>>();
            for (int n : List.of(1, 2, 3)) answers.add(pool.submit(() -> n * n));
            for (var answer : answers) log(answer.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
