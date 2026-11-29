package com.example.example.executorservice.module16_virtualthreads;


/**
 * Topic: Thread Of Virtual
 *
 * Difficulty: Advanced
 *
 * What is it?
 * The virtual thread builder configures identity before creating a thread.
 *
 * Why do we need it?
 * Execute many independent blocking requests.
 *
 * How does it work internally?
 * The virtual thread builder configures identity before creating a thread.
 *
 * Step-by-step execution:
 * 1. Configure a virtual thread builder.
 * 2. Start a named task.
 * 3. Check the resulting identity.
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
 * Interview questions: What controls thread of virtual in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [lookup-1] builder started me
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P03_ThreadOfVirtualExample {
    public static void main(String[] args) throws Exception {
        // Configure a virtual thread builder.
        var builder = Thread.ofVirtual().name("lookup-", 1);
        var worker = builder.start(() -> log("builder started me"));
        worker.join();
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
