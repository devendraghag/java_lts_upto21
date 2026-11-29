package com.example.example.executorservice.module10_blockingqueue;

import java.util.concurrent.*;

/**
 * Topic: Synchronous Queue
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A SynchronousQueue has zero buffer capacity.
 *
 * Why do we need it?
 * Transfer a job directly to an available consumer.
 *
 * How does it work internally?
 * put pairs with a consumer take.
 *
 * Step-by-step execution:
 * 1. Submit a consumer that takes.
 * 2. Put a value into the zero-slot handoff.
 * 3. Read the consumer result.
 *
 * Architecture diagram:
 * <pre>{@code
 * Producer -> queue -> consumer
 * }</pre>
 *
 * Real-world use case: Buffer work between stages of a pipeline.
 *
 * Advantages: No application backlog is retained in the handoff queue.
 *
 * Disadvantages: A producer needs a paired consumer or an alternative admission policy.
 *
 * Common mistakes: Interpreting zero queue size as zero load.
 *
 * Interview questions: How many waiting elements does SynchronousQueue hold?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] direct transfer
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P04_SynchronousQueueExample {
    public static void main(String[] args) throws Exception {
        // Submit a consumer that takes.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var handoff = new SynchronousQueue<String>();
            var consumer = pool.submit(() -> handoff.take());
            handoff.put("direct transfer");
            log(consumer.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
