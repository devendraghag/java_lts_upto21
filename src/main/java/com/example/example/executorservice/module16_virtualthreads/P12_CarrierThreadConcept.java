package com.example.example.executorservice.module16_virtualthreads;

import java.util.concurrent.*;

/**
 * Topic: Carrier Thread Concept
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A carrier is a platform thread on which the JVM runs a mounted virtual thread.
 *
 * Why do we need it?
 * Execute many independent blocking requests.
 *
 * How does it work internally?
 * currentThread identifies the virtual thread.
 *
 * Step-by-step execution:
 * 1. Run a probe inside the virtual thread.
 * 2. Read its logical thread flag.
 * 3. Trace the conceptual scheduler diagram.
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
 * Interview questions: What does currentThread identify inside a virtual thread?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [virtual-21] application sees virtual=true
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P12_CarrierThreadConcept {
    public static void main(String[] args) throws Exception {
        // Run a probe inside the virtual thread.
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            pool.submit(() -> log("application sees virtual=" + Thread.currentThread().isVirtual())).get();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
