package com.example.example.executorservice.module10_blockingqueue;

import java.util.concurrent.*;

/**
 * Topic: Linked Blocking Queue
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Linked nodes grow with occupancy.
 *
 * Why do we need it?
 * Buffer work between stages of a pipeline.
 *
 * How does it work internally?
 * Supplying a capacity bounds the retained backlog.
 *
 * Step-by-step execution:
 * 1. Offer three entries to two slots.
 * 2. Observe the failed third offer.
 * 3. Remove the oldest entry.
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
 * Interview questions: Can a LinkedBlockingQueue have a fixed capacity?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] false
 * [main] a
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P03_LinkedBlockingQueueExample {
    public static void main(String[] args) throws Exception {
        // Offer three entries to two slots.
        var queue = new LinkedBlockingQueue<String>(2);
        queue.offer("a");
        queue.offer("b");
        log(queue.offer("c"));
        log(queue.poll());
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
