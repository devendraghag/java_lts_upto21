package com.example.example.executorservice.module18_realtime;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Parallel Email Sms Push Notification
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Independent channel sends may finish in any order.
 *
 * Why do we need it?
 * Submit one action per channel.
 *
 * How does it work internally?
 * A real notification system needs durable retries when delivery matters.
 *
 * Step-by-step execution:
 * 1. Submit one action per channel.
 * 2. Simulate independent deliveries.
 * 3. Inspect the channel and worker logs.
 *
 * Architecture diagram:
 * <pre>{@code
 * Notification request -> workers -> email / SMS / push -> delivery logs
 * }</pre>
 *
 * Real-world use case: Process service requests with explicit resource limits.
 *
 * Advantages: Independent operations can overlap.
 *
 * Disadvantages: In-process tasks depend on application lifetime.
 *
 * Common mistakes: Creating a platform pool for every request.
 *
 * Channel deliveries are independent. Apply a deadline and an idempotency key per channel.
 * Store per-channel status so retrying SMS cannot duplicate an already delivered email.
 *
 * Interview questions: What controls parallel email sms push notification in this program? Which
 * part would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] email delivered
 * [pool-1-thread-2] SMS delivered
 * [pool-1-thread-1] push delivered
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P03_ParallelEmailSmsPushNotification {
    public static void main(String[] args) throws Exception {
        // Submit one action per channel.
        try (var pool = Executors.newFixedThreadPool(2)) {
            for (String channel : List.of("email", "SMS", "push")) {
                pool.execute(() -> log(io(channel + " delivered")));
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
