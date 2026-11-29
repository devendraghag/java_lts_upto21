package com.example.example.executorservice.module18_realtime;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.*;

/**
 * Topic: Third Party Api Concurrency Limit
 *
 * Difficulty: Advanced
 *
 * What is it?
 * An in-flight call limit protects a partner API.
 *
 * Why do we need it?
 * Limit simultaneous partner calls.
 *
 * How does it work internally?
 * Requests-per-second quotas require a separate rate limiter.
 *
 * Step-by-step execution:
 * 1. Limit simultaneous partner calls.
 * 2. Track the active high-water mark.
 * 3. Check it against capacity.
 *
 * Architecture diagram:
 * <pre>{@code
 * Partner requests -> two permits -> simulated partner API -> release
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
 * Permit acquisition controls concurrent calls. Add a bounded wait and respect independent rate
 * quotas. Count partner timeouts and avoid retry storms after partial failures.
 *
 * Interview questions: What controls third party api concurrency limit in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] peak simultaneous calls=2
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P12_ThirdPartyApiConcurrencyLimit {
    public static void main(String[] args) throws Exception {
        // Limit simultaneous partner calls.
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
                        return io("external response");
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
