package com.example.example.executorservice.module20_interview;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.*;

/**
 * Topic: Virtual Thread Concurrency Limit
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A semaphore caps simultaneous downstream calls even when the executor can create many virtual
 * threads.
 *
 * Why do we need it?
 * Run tasks on virtual threads and cap simultaneous external calls.
 *
 * How does it work internally?
 * A semaphore caps simultaneous downstream calls even when the executor can create many virtual
 * threads.
 *
 * Step-by-step execution:
 * 1. Start virtual threads for independent calls.
 * 2. Limit resource access with two permits.
 * 3. Verify peak use.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: bound admission using a connection pool or a bounded request
 * queue.
 *
 * Advantages: Permits separate allowed resource concurrency from thread count.
 *
 * Disadvantages: An unbounded number of callers can still wait for permits.
 *
 * Common mistakes: Releasing a permit when acquisition failed.
 *
 * Interview questions: Run tasks on virtual threads and cap simultaneous external calls.
 * Follow-up: What extra limit would bound waiting request memory?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] peak simultaneous calls=2
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P20_VirtualThreadConcurrencyLimit {
    public static void main(String[] args) throws Exception {
        // Start virtual threads for independent calls.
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
