package com.example.example.executorservice.module18_realtime;

import java.util.concurrent.*;

/**
 * Topic: Multiple Database Query Simulation
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Separate simulated reads can overlap.
 *
 * Why do we need it?
 * Start two simulated database reads.
 *
 * How does it work internally?
 * Real queries require independent connections or safe driver-managed access.
 *
 * Step-by-step execution:
 * 1. Start two simulated database reads.
 * 2. Allow independent waits to overlap.
 * 3. Collect both counts.
 *
 * Architecture diagram:
 * <pre>{@code
 * Query API -> workers -> users / orders -> joined counts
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
 * Parallel reads consume two downstream query slots. Use client-side query timeouts and a
 * consistent snapshot if the two counts must describe the same database instant.
 *
 * Interview questions: What controls multiple database query simulation in this program? Which
 * part would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] users=3, orders=7
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P08_MultipleDatabaseQuerySimulation {
    public static void main(String[] args) throws Exception {
        // Start two simulated database reads.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var users = pool.submit(() -> io("users=3"));
            var orders = pool.submit(() -> io("orders=7"));
            log(users.get() + ", " + orders.get());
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
