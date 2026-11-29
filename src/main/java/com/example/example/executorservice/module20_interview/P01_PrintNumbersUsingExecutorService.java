package com.example.example.executorservice.module20_interview;

import java.util.concurrent.*;

/**
 * Topic: Print Numbers Using Executor Service
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A single FIFO worker preserves submission order for number printing.
 *
 * Why do we need it?
 * Print 1 through 5 in order using an executor.
 *
 * How does it work internally?
 * A single FIFO worker preserves submission order for number printing.
 *
 * Step-by-step execution:
 * 1. Submit numbers in ascending order.
 * 2. Use a single worker.
 * 3. Read the ordered sequence.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: print sequentially when no asynchronous boundary is needed.
 *
 * Advantages: Small inputs make correctness easy to check.
 *
 * Disadvantages: Production workloads need independent capacity tests.
 *
 * Common mistakes: Relying on timing to enforce ordering.
 *
 * Interview questions: Print 1 through 5 in order using an executor. Follow-up: How does changing
 * to two workers affect the guarantee?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] 1
 * [pool-1-thread-1] 2
 * [pool-1-thread-1] 3
 * [pool-1-thread-1] 4
 * [pool-1-thread-1] 5
 * </pre>
 * The single FIFO worker guarantees ascending order.
 */
public class P01_PrintNumbersUsingExecutorService {
    public static void main(String[] args) throws Exception {
        // Submit numbers in ascending order.
        try (var pool = Executors.newSingleThreadExecutor()) {
            for (int i = 1; i <= 5; i++) {
                int value = i;
                pool.execute(() -> log(value));
            }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
