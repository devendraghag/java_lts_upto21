package com.example.example.executorservice.module10_blockingqueue;

import java.util.concurrent.*;

/**
 * Topic: Array Blocking Queue
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * An array-backed FIFO reserves fixed capacity.
 *
 * Why do we need it?
 * Buffer work between stages of a pipeline.
 *
 * How does it work internally?
 * take removes the oldest element.
 *
 * Step-by-step execution:
 * 1. Fill a two-slot array queue.
 * 2. Read remaining capacity.
 * 3. Take the FIFO head.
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
 * Interview questions: What controls array blocking queue in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] remaining=0
 * [main] 1
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P02_ArrayBlockingQueueExample {
    public static void main(String[] args) throws Exception {
        // Fill a two-slot array queue.
        var queue = new ArrayBlockingQueue<Integer>(2);
        queue.put(1);
        queue.put(2);
        log("remaining=" + queue.remainingCapacity());
        log(queue.take());
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
