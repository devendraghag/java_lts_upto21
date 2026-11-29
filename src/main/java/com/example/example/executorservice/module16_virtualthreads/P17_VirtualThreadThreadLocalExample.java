package com.example.example.executorservice.module16_virtualthreads;

import java.util.concurrent.*;

/**
 * Topic: Virtual Thread Thread Local
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Each virtual thread owns ThreadLocal values.
 *
 * Why do we need it?
 * Attach a trace or user ID to request processing.
 *
 * How does it work internally?
 * Large per-thread caches multiply memory use at high concurrency.
 *
 * Step-by-step execution:
 * 1. Set a request value inside a virtual thread.
 * 2. Read it locally.
 * 3. Remove it on exit.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task -> virtual thread -> JVM scheduler -> carrier
 * }</pre>
 *
 * Real-world use case: Handle many concurrent blocking requests.
 *
 * Advantages: Context is directly available to code running on the same thread.
 *
 * Disadvantages: Pooled workers can retain stale values across unrelated tasks.
 *
 * Common mistakes: Failing to clean up a worker's context in finally.
 *
 * Interview questions: What controls virtual thread thread local in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [virtual-21] request-7
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P17_VirtualThreadThreadLocalExample {
    public static void main(String[] args) throws Exception {
        // Set a request value inside a virtual thread.
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var trace = new ThreadLocal<String>();
            pool.execute(() -> { trace.set("request-7"); try { log(trace.get()); } finally { trace.remove(); } });
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
