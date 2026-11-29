package com.example.example.executorservice.module03_threadpools;

import java.util.concurrent.*;

/**
 * Topic: Schedule With Fixed Delay
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Fixed delay measures the interval from completion to eligibility of the next invocation.
 *
 * Why do we need it?
 * Run periodic checks or a one-time reminder.
 *
 * How does it work internally?
 * Fixed delay measures the interval from completion to eligibility of the next invocation. A
 * scheduled pool creates reusable platform workers up to its core target as work arrives. Busy
 * workers leave tasks in an unbounded delay-ordered queue. Core workers normally remain idle
 * between jobs. New submissions after shutdown are rejected by default.
 *
 * Step-by-step execution:
 * 1. Start a fixed-delay series.
 * 2. Observe three ticks.
 * 3. Cancel after the latch opens.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> pool policy -> workers -> tasks
 * }</pre>
 *
 * Real-world use case: Choose execution capacity for a service.
 *
 * Advantages: A worker sleeps until eligible work exists.
 *
 * Disadvantages: Long jobs delay other eligible tasks, especially with a single scheduler worker.
 *
 * Common mistakes: Assuming cancellation always removes the queue entry immediately.
 *
 * Interview questions: From which instant is a fixed delay measured?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] tick ns=95636939204200
 * [pool-1-thread-1] tick ns=95636987795700
 * [pool-1-thread-1] tick ns=95637002928000
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P12_ScheduleWithFixedDelay {
    public static void main(String[] args) throws Exception {
        // Start a fixed-delay series.
        try (var pool = Executors.newScheduledThreadPool(2)) {
            var ticks = new CountDownLatch(3);
            var series = pool.scheduleWithFixedDelay(() -> {
                log("tick ns=" + System.nanoTime());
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

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
