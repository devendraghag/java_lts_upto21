package com.example.example.executorservice.module18_realtime;

import java.util.concurrent.*;

/**
 * Topic: Asynchronous Audit Logging
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Enqueuing an audit event decouples request latency from local writing.
 *
 * Why do we need it?
 * Submit an audit write.
 *
 * How does it work internally?
 * A process crash can lose in-memory events. Kafka or a durable outbox can persist required
 * events.
 *
 * Step-by-step execution:
 * 1. Submit an audit write.
 * 2. Allow request processing to continue.
 * 3. Observe completion of the local write.
 *
 * Architecture diagram:
 * <pre>{@code
 * Request -> local executor -> audit write
 *    +-----> continue request
 * }</pre>
 *
 * Real-world use case: Process service requests with explicit resource limits.
 *
 * Advantages: Independent operations can overlap.
 *
 * Disadvantages: In-process tasks depend on application lifetime.
 *
 * Common mistakes: Creating a platform pool for every request.
 *
 * The request can continue before its audit completes. Track write failures and flush before
 * orderly shutdown. Required audit delivery needs persistent recovery across crashes.
 *
 * Interview questions: Can an asynchronous in-process audit guarantee delivery after a crash?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] request thread free
 * [pool-1-thread-1] audit order-7
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P17_AsynchronousAuditLogging {
    public static void main(String[] args) throws Exception {
        // Submit an audit write.
        try (var pool = Executors.newSingleThreadExecutor()) {
            var entry = pool.submit(() -> log(io("audit order-7")));
            log("request thread free");
            entry.get();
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
