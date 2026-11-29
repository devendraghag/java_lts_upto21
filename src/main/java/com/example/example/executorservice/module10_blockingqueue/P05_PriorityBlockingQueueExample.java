package com.example.example.executorservice.module10_blockingqueue;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Priority Blocking Queue
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Natural ordering selects the smallest waiting number.
 *
 * Why do we need it?
 * Buffer work between stages of a pipeline.
 *
 * How does it work internally?
 * Equal priority does not guarantee FIFO.
 *
 * Step-by-step execution:
 * 1. Add priorities in mixed order.
 * 2. Remove the least value each time.
 * 3. Compare with insertion order.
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
 * Interview questions: Does priority ordering guarantee FIFO for ties?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 1
 * [main] 5
 * [main] 8
 * </pre>
 * Removal order is guaranteed here because all priorities are distinct.
 */
public class P05_PriorityBlockingQueueExample {
    public static void main(String[] args) throws Exception {
        // Add priorities in mixed order.
        var queue = new PriorityBlockingQueue<Integer>();
        queue.addAll(List.of(8, 1, 5));
        while (!queue.isEmpty()) log(queue.take());
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
