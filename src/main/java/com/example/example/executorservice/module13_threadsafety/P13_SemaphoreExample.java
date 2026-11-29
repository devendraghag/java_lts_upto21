package com.example.example.executorservice.module13_threadsafety;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.*;

/**
 * Topic: Semaphore
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A semaphore grants at most two simultaneous entries.
 *
 * Why do we need it?
 * Protect a small number of database connections or partner slots.
 *
 * How does it work internally?
 * Release only after acquisition succeeds.
 *
 * Step-by-step execution:
 * 1. Acquire a permit before each simulated call.
 * 2. Track concurrent entries.
 * 3. Release and inspect peak use.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task A / Task B -> shared state -> observation
 * }</pre>
 *
 * Real-world use case: Protect shared application state under load.
 *
 * Advantages: Permits separate allowed resource concurrency from thread count.
 *
 * Disadvantages: An unbounded number of callers can still wait for permits.
 *
 * Common mistakes: Releasing a permit when acquisition failed.
 *
 * Interview questions: What controls semaphore in this program? Which assumption about execution
 * would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] peak simultaneous calls=2
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P13_SemaphoreExample {
    public static void main(String[] args) throws Exception {
        // Acquire a permit before each simulated call.
        try (var pool = Executors.newFixedThreadPool(4)) {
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
