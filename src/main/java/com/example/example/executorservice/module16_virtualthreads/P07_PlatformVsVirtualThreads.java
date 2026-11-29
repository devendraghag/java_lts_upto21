package com.example.example.executorservice.module16_virtualthreads;


/**
 * Topic: Platform Vs Virtual Threads
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Both support the Thread API.
 *
 * Why do we need it?
 * Execute many independent blocking requests.
 *
 * How does it work internally?
 * Platform threads use OS scheduling while virtual threads use JVM scheduling.
 *
 * Step-by-step execution:
 * 1. Run one probe on both thread types.
 * 2. Read each virtual flag.
 * 3. Join both threads.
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
 * Interview questions: What controls platform vs virtual threads in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [Thread-0] virtual=false
 * [virtual-22] virtual=true
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P07_PlatformVsVirtualThreads {
    public static void main(String[] args) throws Exception {
        // Run one probe on both thread types.
        Runnable inspect = () -> log("virtual=" + Thread.currentThread().isVirtual());
        var platform = Thread.ofPlatform().start(inspect);
        var virtual = Thread.ofVirtual().start(inspect);
        platform.join();
        virtual.join();
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
