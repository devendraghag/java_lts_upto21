package com.example.example.executorservice.module13_threadsafety;

import java.util.concurrent.*;

/**
 * Topic: Thread Local Memory Leak Prevention
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A reused worker retains its ThreadLocal values between tasks.
 *
 * Why do we need it?
 * Attach a trace or user ID to request processing.
 *
 * How does it work internally?
 * remove in finally clears stale request data.
 *
 * Step-by-step execution:
 * 1. Set context on the reused worker.
 * 2. Remove it in finally.
 * 3. Read from a later request.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task A / Task B -> shared state -> observation
 * }</pre>
 *
 * Real-world use case: Protect shared application state under load.
 *
 * Advantages: Context is directly available to code running on the same thread.
 *
 * Disadvantages: Pooled workers can retain stale values across unrelated tasks.
 *
 * Common mistakes: Failing to clean up a worker's context in finally.
 *
 * Interview questions: How can a reused worker reveal an earlier user's data?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] alice
 * [main] next request sees null
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P17_ThreadLocalMemoryLeakPrevention {
    public static void main(String[] args) throws Exception {
        // Set context on the reused worker.
        try (var pool = Executors.newSingleThreadExecutor()) {
            var context = new ThreadLocal<String>();
            pool.submit(() -> {
                context.set("alice");
                try { log(context.get()); } finally { context.remove(); }
            }).get();
            log("next request sees " + pool.submit(context::get).get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
