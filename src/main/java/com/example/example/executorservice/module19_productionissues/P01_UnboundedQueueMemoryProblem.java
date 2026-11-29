package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Unbounded Queue Memory Problem
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Twenty queued jobs model backlog growth safely.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * Heap samples and rising queue age expose retained payloads.
 *
 * Step-by-step execution:
 * 1. Hold a worker.
 * 2. Submit twenty waiting jobs.
 * 3. Measure retained work before releasing it.
 *
 * Architecture diagram:
 * <pre>{@code
 * Small workload -> constrained resource -> symptom -> diagnosis
 * }</pre>
 *
 * Real-world use case: Diagnose service stalls using bounded reproductions.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started. Twenty
 * queued jobs model backlog growth safely. Heap samples and rising queue age expose retained
 * payloads.
 *
 * Watch queue length and oldest queued age while completed-task rate stalls. A heap histogram
 * can identify request payloads retained by queued Runnables. Bound admission and decide how
 * excess jobs are reported.
 *
 * Interview questions: What small experiment reveals unbounded backlog growth?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] retained jobs=20
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P01_UnboundedQueueMemoryProblem {
    public static void main(String[] args) throws Exception {
        // Hold a worker.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>())) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            try {
                for (int i = 0; i < 20; i++) pool.execute(() -> io("slow"));
                log("retained jobs=" + pool.getQueue().size());
            } finally { release.countDown(); }
        }
    }

    private static void await(CountDownLatch gate) {
        try {
            if (!gate.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Gate timed out");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    // Stand-in for a blocking downstream call. No network access is needed.
    private static String io(String result) {
        try {
            Thread.sleep(20);
            return result;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new CancellationException("Call interrupted");
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
