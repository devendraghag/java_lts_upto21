package com.example.example.executorservice.module16_virtualthreads;

import java.util.concurrent.*;

/**
 * Topic: Virtual Thread Cancellation
 *
 * Difficulty: Advanced
 *
 * What is it?
 * The per-task executor can interrupt the virtual thread when its Future is cancelled with
 * interruption enabled.
 *
 * Why do we need it?
 * Abandon a lookup when its requester leaves.
 *
 * How does it work internally?
 * The per-task executor can interrupt the virtual thread when its Future is cancelled with
 * interruption enabled.
 *
 * Step-by-step execution:
 * 1. Wait until the virtual task starts.
 * 2. Cancel its Future with interruption.
 * 3. Observe the interrupt flag.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task -> virtual thread -> JVM scheduler -> carrier
 * }</pre>
 *
 * Real-world use case: Handle many concurrent blocking requests.
 *
 * Advantages: Interruption lets cooperative tasks release resources early.
 *
 * Disadvantages: A task can ignore interruption or finish side effects during cancellation.
 *
 * Common mistakes: Treating successful cancellation as proof the runner has exited.
 *
 * Interview questions: What controls virtual thread cancellation in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [virtual-21] interrupted=true
 * [main] cancel=true
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P18_VirtualThreadCancellation {
    public static void main(String[] args) throws Exception {
        // Wait until the virtual task starts.
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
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
