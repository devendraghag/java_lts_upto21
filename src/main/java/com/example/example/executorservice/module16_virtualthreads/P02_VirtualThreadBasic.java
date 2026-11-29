package com.example.example.executorservice.module16_virtualthreads;


/**
 * Topic: Virtual Thread Basic
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A virtual thread is a Java Thread scheduled by the JVM.
 *
 * Why do we need it?
 * Execute many independent blocking requests.
 *
 * How does it work internally?
 * Its execution stack can be stored on the heap.
 *
 * Step-by-step execution:
 * 1. Build an unstarted virtual thread.
 * 2. Start the thread.
 * 3. Join after its probe.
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
 * Interview questions: Where can a suspended virtual thread keep its stack state?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [virtual-21] true
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P02_VirtualThreadBasic {
    public static void main(String[] args) throws Exception {
        // Build an unstarted virtual thread.
        var worker = Thread.ofVirtual().unstarted(() -> log(Thread.currentThread().isVirtual()));
        worker.start();
        worker.join();
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
