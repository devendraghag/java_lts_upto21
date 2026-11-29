package com.example.example.executorservice.module16_virtualthreads;

import java.util.concurrent.*;

/**
 * Topic: Virtual Thread Mount Unmount Concept
 *
 * Difficulty: Advanced
 *
 * What is it?
 * At supported blocking points a virtual thread can unmount and later resume on a carrier.
 *
 * Why do we need it?
 * Execute many independent blocking requests.
 *
 * How does it work internally?
 * These log lines show application progress only.
 *
 * Step-by-step execution:
 * 1. Log before and after simulated blocking.
 * 2. Compare the logical thread identity.
 * 3. Distinguish application observations from JVM scheduling.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task -> virtual thread -> JVM scheduler -> carrier
 * }</pre>
 *
 * Real-world use case: Handle many concurrent blocking requests.
 *
 * Advantages: Virtual threads allow sequential code to park without dedicated OS threads for many
 * waits.
 *
 * Disadvantages: CPU and downstream capacity remain shared limits.
 *
 * Common mistakes: Pooling virtual threads as a substitute for connection admission control.
 *
 * Interview questions: What controls virtual thread mount unmount concept in this program? Which
 * part would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [virtual-21] before wait
 * [virtual-21] after wait
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P13_VirtualThreadMountUnmountConcept {
    public static void main(String[] args) throws Exception {
        // Log before and after simulated blocking.
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            pool.submit(() -> { log("before wait"); io("simulated read"); log("after wait"); }).get();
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
