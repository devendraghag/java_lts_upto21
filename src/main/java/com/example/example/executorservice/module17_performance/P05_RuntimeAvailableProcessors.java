package com.example.example.executorservice.module17_performance;


/**
 * Topic: Runtime Available Processors
 *
 * Difficulty: Advanced
 *
 * What is it?
 * The runtime reports processors available to this JVM.
 *
 * Why do we need it?
 * Tune capacity using measured service behavior.
 *
 * How does it work internally?
 * The number can reflect container quotas and can change.
 *
 * Step-by-step execution:
 * 1. Query the runtime processor count.
 * 2. Read the environment-specific value.
 * 3. Use it as a sizing input.
 *
 * Architecture diagram:
 * <pre>{@code
 * Workload -> executor -> sample -> interpretation
 * }</pre>
 *
 * Real-world use case: Tune capacity using measured service behavior.
 *
 * Advantages: Metrics expose pressure and trends.
 *
 * Disadvantages: Snapshots and short timings have limited precision.
 *
 * Common mistakes: Treating a single timing as a benchmark.
 *
 * Interview questions: What controls runtime available processors in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] JVM-visible processors=8
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P05_RuntimeAvailableProcessors {
    public static void main(String[] args) throws Exception {
        // Query the runtime processor count.
        log("JVM-visible processors=" + Runtime.getRuntime().availableProcessors());
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
