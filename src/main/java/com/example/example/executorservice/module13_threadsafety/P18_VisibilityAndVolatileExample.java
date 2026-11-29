package com.example.example.executorservice.module13_threadsafety;

import java.util.concurrent.*;

/**
 * Topic: Visibility And Volatile
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A volatile write publishes the flag to readers.
 *
 * Why do we need it?
 * Compare elapsed time for alternative execution strategies.
 *
 * How does it work internally?
 * Volatile does not make a compound increment atomic.
 *
 * Step-by-step execution:
 * 1. Start the reader.
 * 2. Publish a volatile flag.
 * 3. Join the reader and inspect its observation.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task A / Task B -> shared state -> observation
 * }</pre>
 *
 * Real-world use case: Protect shared application state under load.
 *
 * Advantages: A monotonic elapsed clock is suitable for measuring intervals.
 *
 * Disadvantages: JIT, GC, scheduling and startup can dominate short measurements.
 *
 * Common mistakes: Publishing one run as a production throughput guarantee.
 *
 * Interview questions: What controls visibility and volatile in this program? Which assumption
 * about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [Thread-0] published=true
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P18_VisibilityAndVolatileExample {
    public static void main(String[] args) throws Exception {
        // Start the reader.
        var signal = new Signal();
        Thread worker = Thread.ofPlatform().start(() -> {
            long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            while (!signal.ready && System.nanoTime() < end) Thread.onSpinWait();
            log("published=" + signal.ready);
        });
        signal.ready = true;
        worker.join();
    }

    private static final class Signal { volatile boolean ready; }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
