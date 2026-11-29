package com.example.example.executorservice.module18_realtime;

import java.util.concurrent.*;

/**
 * Topic: Thread Local Context Propagation
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Capture context at submission and install it around worker execution.
 *
 * Why do we need it?
 * Capture request context on main.
 *
 * How does it work internally?
 * Clean up both ends to avoid cross-request leakage.
 *
 * Step-by-step execution:
 * 1. Capture request context on main.
 * 2. Install it on the worker for one task.
 * 3. Remove it on both threads.
 *
 * Architecture diagram:
 * <pre>{@code
 * Request thread -> captured trace -> worker context -> cleanup
 * }</pre>
 *
 * Real-world use case: Process service requests with explicit resource limits.
 *
 * Advantages: Context is directly available to code running on the same thread.
 *
 * Disadvantages: Pooled workers can retain stale values across unrelated tasks.
 *
 * Common mistakes: Failing to clean up a worker's context in finally.
 *
 * Capture only the request data that crosses the asynchronous boundary. Always clean up the
 * worker even after a downstream timeout. Avoid retaining an entire request object with a
 * captured trace.
 *
 * Interview questions: How do you propagate a request ID without leaking it?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] trace-7
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P19_ThreadLocalContextPropagation {
    public static void main(String[] args) throws Exception {
        // Capture request context on main.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var context = new ThreadLocal<String>();
            context.set("trace-7");
            try {
                String captured = context.get();
                pool.submit(() -> {
                    context.set(captured);
                    try { log(context.get()); } finally { context.remove(); }
                }).get();
            } finally { context.remove(); }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
