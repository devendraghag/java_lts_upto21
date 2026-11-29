package com.example.example.executorservice.module10_blockingqueue;

import java.util.concurrent.*;

/**
 * Topic: Delay Queue
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * DelayQueue makes its head removable only after its delay expires.
 *
 * Why do we need it?
 * Compare elapsed time for alternative execution strategies.
 *
 * How does it work internally?
 * ScheduledThreadPoolExecutor uses its own delayed work queue.
 *
 * Step-by-step execution:
 * 1. Create a monotonic expiry time.
 * 2. Insert a delayed reminder.
 * 3. Take it after eligibility.
 *
 * Architecture diagram:
 * <pre>{@code
 * Producer -> queue -> consumer
 * }</pre>
 *
 * Real-world use case: Buffer work between stages of a pipeline.
 *
 * Advantages: A monotonic elapsed clock is suitable for measuring intervals.
 *
 * Disadvantages: JIT, GC, scheduling and startup can dominate short measurements.
 *
 * Common mistakes: Publishing one run as a production throughput guarantee.
 *
 * Interview questions: Why can a nonempty DelayQueue make take wait?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] Reminder[due=95650602924700]
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P06_DelayQueueExample {
    public static void main(String[] args) throws Exception {
        // Create a monotonic expiry time.
        var queue = new DelayQueue<Reminder>();
        queue.add(new Reminder(System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(25)));
        log(queue.take());
    }

    private record Reminder(long due) implements Delayed {
        public long getDelay(TimeUnit unit) {
            return unit.convert(due - System.nanoTime(), TimeUnit.NANOSECONDS);
        }
        public int compareTo(Delayed other) {
            return Long.compare(due, ((Reminder) other).due);
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
