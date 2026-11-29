package com.example.example.executorservice.module02_architecture;

import java.util.concurrent.*;

/**
 * Topic: Executor Service Interface
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * ExecutorService extends Executor with submission, results, bulk operations and lifecycle
 * management.
 *
 * Why do we need it?
 * Trace which component owns thread creation.
 *
 * How does it work internally?
 * ExecutorService extends Executor with submission, results, bulk operations and lifecycle
 * management.
 *
 * Step-by-step execution:
 * 1. Hold the executor through its interface.
 * 2. Submit a calculation.
 * 3. Read its Future.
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
 * Interview questions: What controls executor service interface in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 42
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P02_ExecutorServiceInterfaceExample {
    public static void main(String[] args) throws Exception {
        // Hold the executor through its interface.
        try (ExecutorService service = Executors.newSingleThreadExecutor()) {
            Future<Integer> answer = service.submit(() -> 42);
            log(answer.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
