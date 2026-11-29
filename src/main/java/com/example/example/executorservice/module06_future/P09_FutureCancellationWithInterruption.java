package com.example.example.executorservice.module06_future;

import java.util.concurrent.*;

/**
 * Topic: Future Cancellation With Interruption
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * cancel(true) attempts to interrupt the runner.
 *
 * Why do we need it?
 * Abandon a lookup when its requester leaves.
 *
 * How does it work internally?
 * The body must cooperate to stop promptly.
 *
 * Step-by-step execution:
 * 1. Wait for the runner to enter.
 * 2. Cancel with interruption.
 * 3. Release the safety gate and observe the worker.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> Future -> completion state -> result
 * }</pre>
 *
 * Real-world use case: Coordinate an asynchronous lookup.
 *
 * Advantages: Interruption lets cooperative tasks release resources early.
 *
 * Disadvantages: A task can ignore interruption or finish side effects during cancellation.
 *
 * Common mistakes: Treating successful cancellation as proof the runner has exited.
 *
 * Interview questions: What controls future cancellation with interruption in this program? Which
 * assumption about execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] interrupted=true
 * [main] cancel=true
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P09_FutureCancellationWithInterruption {
    public static void main(String[] args) throws Exception {
        // Wait for the runner to enter.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var started = new CountDownLatch(1);
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            var task = pool.submit(() -> {
                started.countDown();
                await(release);
                log("interrupted=" + Thread.currentThread().isInterrupted());
            });
            await(started);
            try { log("cancel=" + task.cancel(true)); }
            finally { release.countDown(); }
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
