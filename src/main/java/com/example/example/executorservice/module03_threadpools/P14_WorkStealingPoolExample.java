package com.example.example.executorservice.module03_threadpools;

import java.util.concurrent.*;

/**
 * Topic: Work Stealing Pool
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * ForkJoinPool uses worker deques and stealing.
 *
 * Why do we need it?
 * Process independent partitions or recursively split CPU work.
 *
 * How does it work internally?
 * Target parallelism here is two. ForkJoinPool manages workers around a target parallelism. They
 * search local deques, external submissions and other workers for tasks to steal. Idle workers can
 * park. Shutdown rejects new external work.
 *
 * Step-by-step execution:
 * 1. Set target parallelism to two.
 * 2. Dispatch independent partitions.
 * 3. Observe the workers that run them.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> pool policy -> workers -> tasks
 * }</pre>
 *
 * Real-world use case: Choose execution capacity for a service.
 *
 * Advantages: Work stealing redistributes uneven task sizes.
 *
 * Disadvantages: Unmanaged blocking and strict task ordering are poor fits.
 *
 * Common mistakes: Assuming all factories use a bounded FIFO queue.
 *
 * Interview questions: What controls work stealing pool in this program? Which assumption about
 * execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [ForkJoinPool-1-worker-2] partition
 * [ForkJoinPool-1-worker-1] partition
 * [ForkJoinPool-1-worker-1] partition
 * [ForkJoinPool-1-worker-2] partition
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P14_WorkStealingPoolExample {
    public static void main(String[] args) throws Exception {
        // Set target parallelism to two.
        try (var pool = Executors.newWorkStealingPool(2)) {
            for (int i = 0; i < 4; i++) pool.execute(() -> log("partition"));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
