package com.example.example.executorservice.module16_virtualthreads;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Blocking IOWith Virtual Threads
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Simulated blocking calls can park virtual threads and permit other runnable work to use
 * carriers.
 *
 * Why do we need it?
 * Execute many independent blocking requests.
 *
 * How does it work internally?
 * Simulated blocking calls can park virtual threads and permit other runnable work to use
 * carriers.
 *
 * Step-by-step execution:
 * 1. Submit two simulated blocking reads.
 * 2. Wait for both.
 * 3. Assemble the values.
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
 * Interview questions: What controls blocking iowith virtual threads in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] [inventory, price]
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P10_BlockingIOWithVirtualThreads {
    public static void main(String[] args) throws Exception {
        // Submit two simulated blocking reads.
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var a = pool.submit(() -> io("inventory"));
            var b = pool.submit(() -> io("price"));
            log(List.of(a.get(), b.get()));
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
