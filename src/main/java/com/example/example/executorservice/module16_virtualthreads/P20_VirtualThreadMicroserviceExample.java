package com.example.example.executorservice.module16_virtualthreads;

import java.util.concurrent.*;

/**
 * Topic: Virtual Thread Microservice
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Request handlers can use virtual threads for concurrent blocking service calls.
 *
 * Why do we need it?
 * Build a dependent or fan-in service response.
 *
 * How does it work internally?
 * Limit downstream access separately.
 *
 * Step-by-step execution:
 * 1. Start independent service lookups.
 * 2. Overlap their blocking waits.
 * 3. Combine a response.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task -> virtual thread -> JVM scheduler -> carrier
 * }</pre>
 *
 * Real-world use case: Handle many concurrent blocking requests.
 *
 * Advantages: A continuation becomes runnable when its inputs are available.
 *
 * Disadvantages: A blocking continuation can occupy the thread completing its source.
 *
 * Common mistakes: Assuming every stage automatically uses the source's executor.
 *
 * Interview questions: What controls virtual thread microservice in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] book costs 25
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P20_VirtualThreadMicroserviceExample {
    public static void main(String[] args) throws Exception {
        // Start independent service lookups.
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var product = CompletableFuture.supplyAsync(() -> io("book"), pool);
            var price = CompletableFuture.supplyAsync(() -> io("25"), pool);
            log(product.thenCombine(price, (name, cost) -> name + " costs " + cost).join());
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
