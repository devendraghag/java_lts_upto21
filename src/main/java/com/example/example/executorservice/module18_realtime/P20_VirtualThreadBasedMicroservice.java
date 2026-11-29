package com.example.example.executorservice.module18_realtime;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Virtual Thread Based Microservice
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A virtual thread per local call permits straightforward blocking code.
 *
 * Why do we need it?
 * Fan out three blocking service calls.
 *
 * How does it work internally?
 * Share the executor over the service lifetime.
 *
 * Step-by-step execution:
 * 1. Fan out three blocking service calls.
 * 2. Run them on virtual threads.
 * 3. Assemble their results.
 *
 * Architecture diagram:
 * <pre>{@code
 * Product API -> virtual threads -> product / inventory / pricing -> response
 * }</pre>
 *
 * Real-world use case: Process service requests with explicit resource limits.
 *
 * Advantages: Virtual threads allow sequential code to park without dedicated OS threads for many
 * waits.
 *
 * Disadvantages: CPU and downstream capacity remain shared limits.
 *
 * Common mistakes: Pooling virtual threads as a substitute for connection admission control.
 *
 * Each lookup gets a virtual thread. Protect actual database and HTTP connection capacity
 * separately. A real aggregate needs a deadline and a defined response for each missing field.
 *
 * Interview questions: What controls virtual thread based microservice in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] [book, in stock, 25 USD]
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P20_VirtualThreadBasedMicroservice {
    public static void main(String[] args) throws Exception {
        // Fan out three blocking service calls.
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var product = pool.submit(() -> io("book"));
            var inventory = pool.submit(() -> io("in stock"));
            var pricing = pool.submit(() -> io("25 USD"));
            log(List.of(product.get(), inventory.get(), pricing.get()));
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
