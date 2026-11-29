package com.example.example.executorservice.module16_virtualthreads;

import java.util.concurrent.*;

/**
 * Topic: Virtual Thread Pinning Concept
 *
 * Difficulty: Advanced
 *
 * What is it?
 * On Java 21 blocking while holding a monitor can pin a virtual thread to its carrier.
 *
 * Why do we need it?
 * Coordinate access to state shared by concurrent operations.
 *
 * How does it work internally?
 * Java 24 JEP 491 removes monitor-related pinning in ordinary synchronized code. Native frames can
 * still pin.
 * Use JFR or JDK-specific diagnostics for evidence. Thread names do not reveal mounting or
 * pinning.
 *
 * Step-by-step execution:
 * 1. Enter a monitor on a virtual thread.
 * 2. Simulate a blocking operation.
 * 3. Interpret the behavior for the running JDK.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task -> virtual thread -> JVM scheduler -> carrier
 * }</pre>
 *
 * Real-world use case: Handle many concurrent blocking requests.
 *
 * Advantages: A common lock protects the full critical section.
 *
 * Disadvantages: Contention, inconsistent acquisition order or long waits can stall work.
 *
 * Common mistakes: Protecting only a write after reading stale data outside the lock.
 *
 * Interview questions: How did monitor pinning change between Java 21 and Java 24?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [virtual-21] blocking inside monitor
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P19_VirtualThreadPinningConcept {
    public static void main(String[] args) throws Exception {
        // Enter a monitor on a virtual thread.
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            Object monitor = new Object();
            pool.submit(() -> {
                synchronized (monitor) { log(io("blocking inside monitor")); }
            }).get();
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
