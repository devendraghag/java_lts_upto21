package com.example.example.executorservice.module20_interview;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.*;

/**
 * Topic: Parallel List Processing
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Map each element independently and collect in input order.
 *
 * Why do we need it?
 * Square each list element in parallel and preserve input order.
 *
 * How does it work internally?
 * Map each element independently and collect in input order.
 *
 * Step-by-step execution:
 * 1. Build one square operation per input.
 * 2. Dispatch the batch.
 * 3. Collect transformed values in input order.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: parallelStream for a side-effect-free CPU transformation.
 *
 * Advantages: One call establishes a group completion boundary.
 *
 * Disadvantages: A slow member can delay access to the returned group.
 *
 * Common mistakes: Assuming each Future succeeded because invokeAll returned.
 *
 * Interview questions: Square each list element in parallel and preserve input order. Follow-up:
 * When does scheduling cost more than the transformation?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 4
 * [main] 9
 * [main] 16
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P05_ParallelListProcessing {
    public static void main(String[] args) throws Exception {
        // Build one square operation per input.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var calls = new ArrayList<Callable<Integer>>();
            for (int value : List.of(2, 3, 4)) calls.add(() -> value * value);
            for (var square : pool.invokeAll(calls)) log(square.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
