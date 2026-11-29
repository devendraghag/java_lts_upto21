package com.example.example.executorservice.module16_virtualthreads;


/**
 * Topic: Platform Thread Basic
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A platform thread typically maps to one operating system thread for its lifetime.
 *
 * Why do we need it?
 * Handle many concurrent blocking requests.
 *
 * How does it work internally?
 * A platform thread typically maps to one operating system thread for its lifetime.
 *
 * Step-by-step execution:
 * 1. Start a named platform thread.
 * 2. Check its virtual flag.
 * 3. Join it.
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
 * Interview questions: What controls platform thread basic in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [platform] false
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P01_PlatformThreadBasic {
    public static void main(String[] args) throws Exception {
        // Start a named platform thread.
        var thread = Thread.ofPlatform().name("platform").start(() -> log(Thread.currentThread().isVirtual()));
        thread.join();
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
