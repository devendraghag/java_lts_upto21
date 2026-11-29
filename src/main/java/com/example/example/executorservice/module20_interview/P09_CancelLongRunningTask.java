package com.example.example.executorservice.module20_interview;

import java.util.concurrent.*;

/**
 * Topic: Cancel Long Running Task
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Wait for the task to start before cancelling it with interruption.
 *
 * Why do we need it?
 * Cancel a task that has definitely started.
 *
 * How does it work internally?
 * Wait for the task to start before cancelling it with interruption.
 *
 * Step-by-step execution:
 * 1. Start a long-running task.
 * 2. Wait until it enters.
 * 3. Cancel and observe cooperative interruption.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: an explicit cancellation token checked by the task.
 *
 * Advantages: Interruption lets cooperative tasks release resources early.
 *
 * Disadvantages: A task can ignore interruption or finish side effects during cancellation.
 *
 * Common mistakes: Treating successful cancellation as proof the runner has exited.
 *
 * Interview questions: Cancel a task that has definitely started. Follow-up: What happens when its
 * code ignores interruption?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] interrupted=true
 * [main] cancel=true
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P09_CancelLongRunningTask {
    public static void main(String[] args) throws Exception {
        // Start a long-running task.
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
