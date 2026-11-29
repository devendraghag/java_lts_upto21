package com.example.example.executorservice.module17_performance;


/**
 * Topic: Thread Pool Sizing
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Threads approximately equal cores times target utilization times one plus the wait-to-compute
 * ratio.
 *
 * Why do we need it?
 * Tune capacity using measured service behavior.
 *
 * How does it work internally?
 * Measure real waits and validate under load before choosing capacity.
 *
 * Step-by-step execution:
 * 1. Read JVM-visible processors.
 * 2. Apply the wait-to-compute estimate.
 * 3. Compare it with downstream permits.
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
 * Interview questions: How do waiting time and computing time affect a sizing estimate?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] starting estimate=24
 * [main] downstream permits=8
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P04_ThreadPoolSizingExample {
    public static void main(String[] args) throws Exception {
        // Read JVM-visible processors.
        int cores = Runtime.getRuntime().availableProcessors();
        double utilization = 0.75, waitingMs = 30, computingMs = 10;
        int estimate = (int) Math.ceil(cores * utilization * (1 + waitingMs / computingMs));
        log("starting estimate=" + estimate);
        log("downstream permits=8");
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
