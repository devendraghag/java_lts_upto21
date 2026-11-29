package com.example.example.executorservice.module19_productionissues;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.*;

/**
 * Topic: Database Concurrency Limit Solution
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Use admission permits aligned with available connections.
 *
 * Why do we need it?
 * Protect a small number of database connections or partner slots.
 *
 * How does it work internally?
 * Release on every exit and measure time waiting for a permit.
 *
 * Step-by-step execution:
 * 1. Acquire permits before each query.
 * 2. Release even on exceptional exit.
 * 3. Observe the bounded peak.
 *
 * Architecture diagram:
 * <pre>{@code
 * Small workload -> constrained resource -> symptom -> diagnosis
 * }</pre>
 *
 * Real-world use case: Diagnose service stalls using bounded reproductions.
 *
 * Advantages: Permits separate allowed resource concurrency from thread count.
 *
 * Disadvantages: An unbounded number of callers can still wait for permits.
 *
 * Common mistakes: Releasing a permit when acquisition failed. Use admission permits aligned with
 * available connections. Release on every exit and measure time waiting for a permit.
 *
 * Measure connection checkout time, active connections and query duration together. Workers
 * waiting for checkout while all permits are held point to the resource pool. Bound concurrent
 * queries and release connections in finally.
 *
 * Interview questions: What controls database concurrency limit solution in this program? Which
 * part would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] peak simultaneous calls=2
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P16_DatabaseConcurrencyLimitSolution {
    public static void main(String[] args) throws Exception {
        // Acquire permits before each query.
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
                        return io("served");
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
