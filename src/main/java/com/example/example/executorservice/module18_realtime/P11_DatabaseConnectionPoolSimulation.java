package com.example.example.executorservice.module18_realtime;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.*;

/**
 * Topic: Database Connection Pool Simulation
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Two permits simulate finite database connections.
 *
 * Why do we need it?
 * Create two simulated connection permits.
 *
 * How does it work internally?
 * Always release a checked-out slot even when the query fails.
 *
 * Step-by-step execution:
 * 1. Create two simulated connection permits.
 * 2. Acquire before the query.
 * 3. Release after each call.
 *
 * Architecture diagram:
 * <pre>{@code
 * Query tasks -> two permits -> simulated database -> release
 * }</pre>
 *
 * Real-world use case: Process service requests with explicit resource limits.
 *
 * Advantages: Permits separate allowed resource concurrency from thread count.
 *
 * Disadvantages: An unbounded number of callers can still wait for permits.
 *
 * Common mistakes: Releasing a permit when acquisition failed.
 *
 * Virtual threads can wait concurrently for two connection slots. Use a timed checkout under a
 * real request deadline. A failed query must release its acquired connection.
 *
 * Interview questions: What controls database connection pool simulation in this program? Which
 * part would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] peak simultaneous calls=2
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P11_DatabaseConnectionPoolSimulation {
    public static void main(String[] args) throws Exception {
        // Create two simulated connection permits.
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var slots = new Semaphore(2);
            var active = new AtomicInteger();
            var peak = new AtomicInteger();
            var calls = new ArrayList<Callable<String>>();
            for (int i = 0; i < 8; i++) {
                calls.add(() -> {
                    // Acquire before entering the try block so only a held permit is released.
                    slots.acquire();
                    try {
                        peak.accumulateAndGet(active.incrementAndGet(), Math::max);
                        return io("query result");
                    } finally {
                        active.decrementAndGet();
                        slots.release();
                    }
                });
            }
            for (var result : pool.invokeAll(calls)) result.get();
            log("peak simultaneous calls=" + peak.get());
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
