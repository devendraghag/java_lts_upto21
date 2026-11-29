package com.example.example.executorservice.module10_blockingqueue;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Producer Consumer
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A producer blocks when the single slot fills.
 *
 * Why do we need it?
 * Buffer work between stages of a pipeline.
 *
 * How does it work internally?
 * The consumer frees space by taking values.
 *
 * Step-by-step execution:
 * 1. Start a consumer.
 * 2. Put three values through one slot.
 * 3. Collect the consumed sum.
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
 * Interview questions: What controls producer consumer in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] consumed sum=6
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P08_ProducerConsumerExample {
    public static void main(String[] args) throws Exception {
        // Start a consumer.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var queue = new ArrayBlockingQueue<Integer>(1);
            var consumer = pool.submit(() -> {
                int sum = 0;
                for (int i = 0; i < 3; i++) sum += queue.take();
                return sum;
            });
            for (int value : List.of(1, 2, 3)) queue.put(value);
            log("consumed sum=" + consumer.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
