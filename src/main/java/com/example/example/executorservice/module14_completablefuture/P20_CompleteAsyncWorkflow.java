package com.example.example.executorservice.module14_completablefuture;

import java.util.concurrent.*;

/**
 * Topic: Complete Async Workflow
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Dependent payment work starts after order lookup.
 *
 * Why do we need it?
 * Bound the response time of a lookup.
 *
 * How does it work internally?
 * The last stage observes success or a timeout fallback.
 *
 * Step-by-step execution:
 * 1. Fetch the order.
 * 2. Compose a payment lookup with a deadline and fallback.
 * 3. Deliver the final receipt.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> source stage -> continuation -> outcome
 * }</pre>
 *
 * Real-world use case: Compose independent service responses.
 *
 * Advantages: A deadline lets the caller recover from missing or slow results.
 *
 * Disadvantages: A waiting deadline alone may leave work consuming capacity.
 *
 * Common mistakes: Restarting a full timeout budget at every downstream step.
 *
 * Interview questions: What controls complete async workflow in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-2] receipt: order-7 paid
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P20_CompleteAsyncWorkflow {
    public static void main(String[] args) throws Exception {
        // Fetch the order.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var order = CompletableFuture.supplyAsync(() -> io("order-7"), pool);
            var receipt = order.thenCompose(id -> CompletableFuture.supplyAsync(() -> io(id + " paid"), pool))
                    .orTimeout(2, TimeUnit.SECONDS).exceptionally(error -> "pending review");
            receipt.thenAccept(value -> log("receipt: " + value)).join();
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
