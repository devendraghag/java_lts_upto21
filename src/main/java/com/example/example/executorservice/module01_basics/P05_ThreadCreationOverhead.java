package com.example.example.executorservice.module01_basics;


/**
 * Topic: Thread Creation Overhead
 *
 * Difficulty: Beginner
 *
 * What is it?
 * Each start allocates a platform thread and schedules it.
 *
 * Why do we need it?
 * Compare elapsed time for alternative execution strategies.
 *
 * How does it work internally?
 * The measured interval includes joins and JVM warm-up.
 *
 * Step-by-step execution:
 * 1. Read the monotonic clock.
 * 2. Start and join thirty empty platform threads.
 * 3. Print the total elapsed interval.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task -> Thread.start -> run -> join
 * }</pre>
 *
 * Real-world use case: Run independent reports.
 *
 * Advantages: A monotonic elapsed clock is suitable for measuring intervals.
 *
 * Disadvantages: JIT, GC, scheduling and startup can dominate short measurements.
 *
 * Common mistakes: Publishing one run as a production throughput guarantee.
 *
 * Interview questions: What costs appear in a loop that starts and joins platform threads?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 30 starts and joins, ns=124050200
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P05_ThreadCreationOverhead {
    public static void main(String[] args) throws Exception {
        // Read the monotonic clock.
        long start = System.nanoTime();
        for (int i = 0; i < 30; i++) {
            Thread worker = Thread.ofPlatform().start(() -> {});
            worker.join();
        }
        log("30 starts and joins, ns=" + (System.nanoTime() - start));
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
