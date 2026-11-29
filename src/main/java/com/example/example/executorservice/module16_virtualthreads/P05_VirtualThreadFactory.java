package com.example.example.executorservice.module16_virtualthreads;

import java.util.concurrent.*;

/**
 * Topic: Virtual Thread Factory
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A virtual ThreadFactory can name every new per-task thread.
 *
 * Why do we need it?
 * Execute many independent blocking requests.
 *
 * How does it work internally?
 * A virtual ThreadFactory can name every new per-task thread.
 *
 * Step-by-step execution:
 * 1. Create a named virtual factory.
 * 2. Use it in a per-task executor.
 * 3. Inspect a worker name.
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
 * Interview questions: What controls virtual thread factory in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [request-1] named virtual worker
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P05_VirtualThreadFactory {
    public static void main(String[] args) throws Exception {
        // Create a named virtual factory.
        try (var pool = Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("request-", 1).factory())) {
            pool.execute(() -> log("named virtual worker"));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
