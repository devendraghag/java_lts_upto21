package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Backpressure Solution
 *
 * Difficulty: Advanced
 *
 * What is it?
 * CallerRunsPolicy makes the producer do excess work inline.
 *
 * Why do we need it?
 * Throttle a producer when a bounded work queue fills.
 *
 * How does it work internally?
 * Verify thread affinity and caller deadlines before adopting it.
 *
 * Step-by-step execution:
 * 1. Fill the pool.
 * 2. Make the producer execute excess work inline.
 * 3. Observe which thread reports the new job.
 *
 * Architecture diagram:
 * <pre>{@code
 * Small workload -> constrained resource -> symptom -> diagnosis
 * }</pre>
 *
 * Real-world use case: Diagnose service stalls using bounded reproductions.
 *
 * Advantages: Inline execution feeds downstream latency back to the producer.
 *
 * Disadvantages: The caller can hold a lock or belong to a latency-sensitive event loop.
 *
 * Common mistakes: Assuming the policy also runs rejected tasks after shutdown. CallerRunsPolicy
 * makes the producer do excess work inline. Verify thread affinity and caller deadlines before
 * adopting it.
 *
 * Count rejections at submission, separate saturation from shutdown, and inspect caller latency
 * under backpressure. Give overload a visible business response. Reserve durable storage for
 * jobs that must survive a crash.
 *
 * Interview questions: What controls backpressure solution in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] new job
 * [main] submission returned
 * [pool-1-thread-1] old queued job
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P20_BackpressureSolution {
    public static void main(String[] args) throws Exception {
        // Fill the pool.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1), new ThreadPoolExecutor.CallerRunsPolicy())) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            try {
                pool.execute(() -> log("old queued job"));
                try { pool.execute(() -> log("new job")); }
                catch (RejectedExecutionException full) { log("caller sees rejection"); }
                log("submission returned");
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

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
