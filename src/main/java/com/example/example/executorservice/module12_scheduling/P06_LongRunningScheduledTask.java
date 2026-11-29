package com.example.example.executorservice.module12_scheduling;

import java.util.concurrent.*;

/**
 * Topic: Long Running Scheduled Task
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * One periodic task never overlaps itself.
 *
 * Why do we need it?
 * Withdraw jobs whose results are no longer needed.
 *
 * How does it work internally?
 * Overrunning its period makes later invocations eligible immediately.
 *
 * Step-by-step execution:
 * 1. Simulate work longer than the period.
 * 2. Record each completion.
 * 3. Observe that one series stays serial.
 *
 * Architecture diagram:
 * <pre>{@code
 * Clock -> eligible task -> scheduler worker
 * }</pre>
 *
 * Real-world use case: Schedule a periodic maintenance job.
 *
 * Advantages: Queued FutureTasks can skip their callable bodies.
 *
 * Disadvantages: A task already executing may continue if no interrupt is requested.
 *
 * Common mistakes: Assuming cancellation always removes the queue entry immediately.
 *
 * Interview questions: Will an overlong periodic job overlap itself?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] slow ns=95653739648100
 * [pool-1-thread-1] slow ns=95653801187500
 * [pool-1-thread-1] slow ns=95653832893300
 * [pool-1-thread-1] slow ns=95653863162000
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P06_LongRunningScheduledTask {
    public static void main(String[] args) throws Exception {
        // Simulate work longer than the period.
        try (var pool = Executors.newScheduledThreadPool(2)) {
            var ticks = new CountDownLatch(3);
            var series = pool.scheduleAtFixedRate(() -> {
                log(io("slow") + " ns=" + System.nanoTime());
                ticks.countDown();
            }, 0, 10, TimeUnit.MILLISECONDS);
            try {
                await(ticks);
            } finally {
                // Stop future ticks and allow a tick already in progress to finish.
                series.cancel(false);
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
