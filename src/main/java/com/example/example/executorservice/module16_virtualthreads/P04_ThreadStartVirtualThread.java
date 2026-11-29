package com.example.example.executorservice.module16_virtualthreads;


/**
 * Topic: Thread Start Virtual Thread
 *
 * Difficulty: Advanced
 *
 * What is it?
 * startVirtualThread creates and starts a virtual thread in one call.
 *
 * Why do we need it?
 * Handle many concurrent blocking requests.
 *
 * How does it work internally?
 * Join keeps main alive until completion.
 *
 * Step-by-step execution:
 * 1. Start a virtual thread directly.
 * 2. Run its action.
 * 3. Wait for termination.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task -> virtual thread -> JVM scheduler -> carrier
 * }</pre>
 *
 * Real-world use case: Handle many concurrent blocking requests.
 *
 * Advantages: Parking a virtual thread can free its carrier.
 *
 * Disadvantages: Downstream services still have finite capacity.
 *
 * Common mistakes: Sizing database connections by virtual thread count.
 *
 * Interview questions: What controls thread start virtual thread in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [virtual-21] started
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P04_ThreadStartVirtualThread {
    public static void main(String[] args) throws Exception {
        // Start a virtual thread directly.
        Thread worker = Thread.startVirtualThread(() -> log("started"));
        worker.join();
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
