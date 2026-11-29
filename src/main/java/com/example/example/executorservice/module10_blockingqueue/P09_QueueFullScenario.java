package com.example.example.executorservice.module10_blockingqueue;

import java.util.concurrent.*;

/**
 * Topic: Queue Full Scenario
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * offer can fail immediately or after a budget.
 *
 * Why do we need it?
 * Buffer work between stages of a pipeline.
 *
 * How does it work internally?
 * ThreadPoolExecutor normally uses the immediate form.
 *
 * Step-by-step execution:
 * 1. Fill the only slot.
 * 2. Try an immediate offer.
 * 3. Try a time-limited offer.
 *
 * Architecture diagram:
 * <pre>{@code
 * Producer -> queue -> consumer
 * }</pre>
 *
 * Real-world use case: Buffer work between stages of a pipeline.
 *
 * Advantages: A queue defines admission and retrieval rules.
 *
 * Disadvantages: Backlogs consume memory and waiting time.
 *
 * Common mistakes: Treating an approximate size as a reservation.
 *
 * Interview questions: What controls queue full scenario in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] immediate offer=false
 * [main] timed offer=false
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P09_QueueFullScenario {
    public static void main(String[] args) throws Exception {
        // Fill the only slot.
        var queue = new ArrayBlockingQueue<String>(1);
        queue.put("first");
        log("immediate offer=" + queue.offer("next"));
        log("timed offer=" + queue.offer("next", 20, TimeUnit.MILLISECONDS));
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
