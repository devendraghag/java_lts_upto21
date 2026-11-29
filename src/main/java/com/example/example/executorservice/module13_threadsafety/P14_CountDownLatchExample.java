package com.example.example.executorservice.module13_threadsafety;

import java.util.concurrent.*;

/**
 * Topic: Count Down Latch
 *
 * Difficulty: Advanced
 *
 * What is it?
 * CountDownLatch provides a one-shot completion signal.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * Writes before countDown are visible after a successful await.
 *
 * Step-by-step execution:
 * 1. Dispatch two partitions.
 * 2. Signal each completion.
 * 3. Continue after both signals.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task A / Task B -> shared state -> observation
 * }</pre>
 *
 * Real-world use case: Protect shared application state under load.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Interview questions: What controls count down latch in this program? Which assumption about
 * execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] partition ready
 * [pool-1-thread-2] partition ready
 * [main] all ready
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P14_CountDownLatchExample {
    public static void main(String[] args) throws Exception {
        // Dispatch two partitions.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var done = new CountDownLatch(2);
            for (int i = 0; i < 2; i++) pool.execute(() -> {
                try { log("partition ready"); } finally { done.countDown(); }
            });
            await(done);
            log("all ready");
        }
    }

    private static void await(CountDownLatch gate) {
        try {
            if (!gate.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Gate timed out");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
