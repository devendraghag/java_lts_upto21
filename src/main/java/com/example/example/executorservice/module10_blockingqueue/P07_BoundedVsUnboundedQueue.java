package com.example.example.executorservice.module10_blockingqueue;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Bounded Vs Unbounded Queue
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A bounded queue returns false on excess offers.
 *
 * Why do we need it?
 * Buffer work between stages of a pipeline.
 *
 * How does it work internally?
 * An unbounded backlog retains each waiting object.
 *
 * Step-by-step execution:
 * 1. Offer four items to both queues.
 * 2. Inspect accepted offers.
 * 3. Compare retained counts.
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
 * Interview questions: What controls bounded vs unbounded queue in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] accepted=true
 * [main] accepted=true
 * [main] accepted=false
 * [main] accepted=false
 * [main] waiting=2
 * [main] accepted=true
 * [main] accepted=true
 * [main] accepted=true
 * [main] accepted=true
 * [main] waiting=4
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P07_BoundedVsUnboundedQueue {
    public static void main(String[] args) throws Exception {
        // Offer four items to both queues.
        for (BlockingQueue<Integer> queue : List.<BlockingQueue<Integer>>of(
                new ArrayBlockingQueue<>(2), new LinkedBlockingQueue<>())) {
            for (int i = 0; i < 4; i++) log("accepted=" + queue.offer(i));
            log("waiting=" + queue.size());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
