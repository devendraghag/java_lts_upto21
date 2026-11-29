package com.example.example.executorservice.module13_threadsafety;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Thread Local
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Each Thread owns its own ThreadLocal value.
 *
 * Why do we need it?
 * Attach a trace or user ID to request processing.
 *
 * How does it work internally?
 * Concurrent tasks read separate request IDs.
 *
 * Step-by-step execution:
 * 1. Install each task's request ID.
 * 2. Read it on that task's thread.
 * 3. Remove it before exit.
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
 * Interview questions: What controls thread local in this program? Which assumption about
 * execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-2] B
 * [pool-1-thread-1] A
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P16_ThreadLocalExample {
    public static void main(String[] args) throws Exception {
        // Install each task's request ID.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var context = new ThreadLocal<String>();
            for (String id : List.of("A", "B")) pool.execute(() -> {
                context.set(id);
                try { log(context.get()); } finally { context.remove(); }
            });
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
