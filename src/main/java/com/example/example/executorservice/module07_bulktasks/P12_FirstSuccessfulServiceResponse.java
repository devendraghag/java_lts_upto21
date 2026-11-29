package com.example.example.executorservice.module07_bulktasks;

import java.util.List;
import java.io.IOException;
import java.util.concurrent.*;

/**
 * Topic: First Successful Service Response
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A fast failure cannot win invokeAny.
 *
 * Why do we need it?
 * Race interchangeable read-only replicas.
 *
 * How does it work internally?
 * A healthy replica supplies the response.
 *
 * Step-by-step execution:
 * 1. Race a failed east replica against a healthy west replica.
 * 2. Apply a shared deadline.
 * 3. Read the successful reply.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> group of tasks -> result collector
 * }</pre>
 *
 * Real-world use case: Query multiple replicas or gather batch results.
 *
 * Advantages: A single successful reply can satisfy the caller.
 *
 * Disadvantages: Losers may have started side effects before cancellation.
 *
 * Common mistakes: Using a replica race for non-idempotent writes.
 *
 * Interview questions: What controls first successful service response in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] west
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P12_FirstSuccessfulServiceResponse {
    public static void main(String[] args) throws Exception {
        // Race a failed east replica against a healthy west replica.
        try (var pool = Executors.newFixedThreadPool(2)) {
            List<Callable<String>> replicas = List.of(
                    () -> { throw new IOException("east offline"); }, () -> io("west"));
            log(pool.invokeAny(replicas, 2, TimeUnit.SECONDS));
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
