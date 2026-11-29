package com.example.example.executorservice.module18_realtime;

import java.util.concurrent.*;

/**
 * Topic: Graceful Application Shutdown
 *
 * Difficulty: Advanced
 *
 * What is it?
 * An application-owned executor stops admission and drains in-flight work during service shutdown.
 *
 * Why do we need it?
 * Accept an in-flight write.
 *
 * How does it work internally?
 * An application-owned executor stops admission and drains in-flight work during service shutdown.
 *
 * Step-by-step execution:
 * 1. Accept an in-flight write.
 * 2. Stop new admission.
 * 3. Drain or escalate at the deadline.
 *
 * Architecture diagram:
 * <pre>{@code
 * Service stop -> close admission -> drain -> interrupt on expiry
 * }</pre>
 *
 * Real-world use case: Process service requests with explicit resource limits.
 *
 * Advantages: Lifecycle signals distinguish closed admission from complete termination.
 *
 * Disadvantages: Uncooperative tasks can outlive a shutdown request.
 *
 * Common mistakes: Closing clients while accepted tasks still need them.
 *
 * Stop producers before draining accepted writes. Preserve clients until the drain ends.
 * Reconcile work returned by forced shutdown and report unfinished requests.
 *
 * Interview questions: What controls graceful application shutdown in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] persisted
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P15_GracefulApplicationShutdown {
    public static void main(String[] args) throws Exception {
        // Accept an in-flight write.
        try (var pool = Executors.newFixedThreadPool(2)) {
            pool.execute(() -> log(io("persisted")));
            // Close admission while allowing already accepted jobs to finish.
            pool.shutdown();
            try {
                if (!pool.awaitTermination(1, TimeUnit.SECONDS)) {
                    log("returned tasks=" + pool.shutdownNow().size());
                    log("stopped=" + pool.awaitTermination(1, TimeUnit.SECONDS));
                }
            } catch (InterruptedException stopped) {
                pool.shutdownNow();
                Thread.currentThread().interrupt();
            }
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
