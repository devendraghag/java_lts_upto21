package com.example.example.executorservice.module16_virtualthreads;

import java.util.concurrent.*;

/**
 * Topic: Virtual Thread Executor Service
 *
 * Difficulty: Advanced
 *
 * What is it?
 * ExecutorService retains submission, result and lifecycle management when its execution threads
 * are virtual.
 *
 * Why do we need it?
 * Execute many independent blocking requests.
 *
 * How does it work internally?
 * ExecutorService retains submission, result and lifecycle management when its execution threads
 * are virtual.
 *
 * Step-by-step execution:
 * 1. Submit a blocking lookup.
 * 2. Read its Future.
 * 3. Close the service.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task -> virtual thread -> JVM scheduler -> carrier
 * }</pre>
 *
 * Real-world use case: Handle many concurrent blocking requests.
 *
 * Advantages: Virtual threads allow sequential code to park without dedicated OS threads for many
 * waits.
 *
 * Disadvantages: CPU and downstream capacity remain shared limits.
 *
 * Common mistakes: Pooling virtual threads as a substitute for connection admission control.
 *
 * Interview questions: Why use ExecutorService with virtual threads?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] lookup complete
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P06_VirtualThreadExecutorService {
    public static void main(String[] args) throws Exception {
        // Submit a blocking lookup.
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            log(pool.submit(() -> io("lookup complete")).get());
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
