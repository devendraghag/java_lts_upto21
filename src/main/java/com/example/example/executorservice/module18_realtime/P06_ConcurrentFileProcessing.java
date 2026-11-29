package com.example.example.executorservice.module18_realtime;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.*;

/**
 * Topic: Concurrent File Processing
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Independent file analyses can overlap.
 *
 * Why do we need it?
 * Write a small temporary input.
 *
 * How does it work internally?
 * Create and clean up a small temporary input owned by this example.
 *
 * Step-by-step execution:
 * 1. Write a small temporary input.
 * 2. Read line count and byte count concurrently.
 * 3. Remove the owned temporary file.
 *
 * Architecture diagram:
 * <pre>{@code
 * Temporary input -> two readers -> line count / byte count -> summary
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
 * The line and byte reads are independent and the file remains present until both results are
 * obtained. Real batch jobs need file-size and open-file limits plus a policy for unreadable
 * inputs.
 *
 * Interview questions: What controls concurrent file processing in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] lines=2 bytes=16
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P06_ConcurrentFileProcessing {
    public static void main(String[] args) throws Exception {
        // Write a small temporary input.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Path first = Files.createTempFile("executor-orders-", ".txt");
            try {
                Files.writeString(first, "order 1\norder 2\n");
                var count = pool.submit(() -> Files.readAllLines(first).size());
                var bytes = pool.submit(() -> Files.size(first));
                log("lines=" + count.get() + " bytes=" + bytes.get());
            } finally { Files.deleteIfExists(first); }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
