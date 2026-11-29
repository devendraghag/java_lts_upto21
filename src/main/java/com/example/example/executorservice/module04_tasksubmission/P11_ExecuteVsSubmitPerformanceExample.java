package com.example.example.executorservice.module04_tasksubmission;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Execute Vs Submit Performance
 *
 * Difficulty: Beginner
 *
 * What is it?
 * submit typically allocates a wrapper.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * This short run includes queue traffic and warm-up and cannot establish which API is faster.
 *
 * Step-by-step execution:
 * 1. Time a batch of execute calls.
 * 2. Time an equivalent batch with submit.
 * 3. Wait for each batch before comparing.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> execute / submit -> worker -> task
 * }</pre>
 *
 * Real-world use case: Dispatch a job and observe its outcome.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Interview questions: What controls execute vs submit performance in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] submit=false ns=17339400
 * [main] submit=true ns=5233100
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P11_ExecuteVsSubmitPerformanceExample {
    public static void main(String[] args) throws Exception {
        // Time a batch of execute calls.
        try (var pool = Executors.newFixedThreadPool(2)) {
            for (boolean track : List.of(false, true)) {
                var done = new CountDownLatch(1000);
                long start = System.nanoTime();
                for (int i = 0; i < 1000; i++) {
                    if (track) pool.submit(done::countDown);
                    else pool.execute(done::countDown);
                }
                await(done);
                log("submit=" + track + " ns=" + (System.nanoTime() - start));
            }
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
