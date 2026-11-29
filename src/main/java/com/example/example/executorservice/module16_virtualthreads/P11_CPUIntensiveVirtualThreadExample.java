package com.example.example.executorservice.module16_virtualthreads;

import java.util.stream.IntStream;
import java.util.concurrent.*;

/**
 * Topic: CPUIntensive Virtual Thread
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A running calculation consumes carrier CPU time.
 *
 * Why do we need it?
 * Execute many independent blocking requests.
 *
 * How does it work internally?
 * More virtual threads do not create additional processor capacity.
 *
 * Step-by-step execution:
 * 1. Submit a CPU-only reduction.
 * 2. Return its sum.
 * 3. Consider the processor demand.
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
 * Interview questions: Will adding virtual threads accelerate a CPU-bound sum?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 50005000
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P11_CPUIntensiveVirtualThreadExample {
    public static void main(String[] args) throws Exception {
        // Submit a CPU-only reduction.
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var sum = pool.submit(() -> IntStream.rangeClosed(1, 10000).asLongStream().sum());
            log(sum.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
