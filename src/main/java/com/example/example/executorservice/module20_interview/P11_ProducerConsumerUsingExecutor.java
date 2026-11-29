package com.example.example.executorservice.module20_interview;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Producer Consumer Using Executor
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A bounded queue lets the consumer regulate how quickly the producer advances.
 *
 * Why do we need it?
 * Transfer three integers through a bounded queue and compute their sum.
 *
 * How does it work internally?
 * A bounded queue lets the consumer regulate how quickly the producer advances.
 *
 * Step-by-step execution:
 * 1. Start the consumer first.
 * 2. Put three numbers into a bounded queue.
 * 3. Read the consumed sum.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: direct SynchronousQueue handoff.
 *
 * Advantages: Small inputs make correctness easy to check.
 *
 * Disadvantages: Production workloads need independent capacity tests.
 *
 * Common mistakes: Relying on timing to enforce ordering.
 *
 * Interview questions: Transfer three integers through a bounded queue and compute their sum.
 * Follow-up: How should an unknown-length stream signal completion?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] consumed sum=6
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P11_ProducerConsumerUsingExecutor {
    public static void main(String[] args) throws Exception {
        // Start the consumer first.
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
