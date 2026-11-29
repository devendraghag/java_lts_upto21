package com.example.example.executorservice.module03_threadpools;

import java.util.concurrent.*;

/**
 * Topic: Virtual Thread Per Task Executor
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Each submission gets a virtual thread.
 *
 * Why do we need it?
 * Overlap many independent blocking service calls.
 *
 * How does it work internally?
 * The JVM schedules these on carriers. The executor creates a new virtual thread for every task.
 * The JVM schedules runnable virtual threads on carriers. Task threads exit on completion. There
 * is no reusable worker queue or application concurrency cap. Closed executors reject submissions.
 *
 * Step-by-step execution:
 * 1. Create a per-task virtual executor.
 * 2. Submit three probes.
 * 3. Inspect each thread's virtual flag.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> pool policy -> workers -> tasks
 * }</pre>
 *
 * Real-world use case: Choose execution capacity for a service.
 *
 * Advantages: Parking can free a carrier to run another virtual thread.
 *
 * Disadvantages: Memory, CPU and downstream connection capacity still bound throughput.
 *
 * Common mistakes: Pooling virtual threads as a substitute for connection admission control.
 *
 * Interview questions: What controls virtual thread per task executor in this program? Which
 * assumption about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [virtual-21] true
 * [virtual-23] true
 * [virtual-24] true
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P16_VirtualThreadPerTaskExecutor {
    public static void main(String[] args) throws Exception {
        // Create a per-task virtual executor.
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 3; i++) pool.execute(() -> log(Thread.currentThread().isVirtual()));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
