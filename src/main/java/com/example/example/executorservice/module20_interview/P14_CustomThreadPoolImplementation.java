package com.example.example.executorservice.module20_interview;

import java.util.ArrayList;
import java.util.concurrent.*;

/**
 * Topic: Custom Thread Pool Implementation
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Educational pool only.
 *
 * Why do we need it?
 * Build a small worker pool with a bounded queue and orderly stop.
 *
 * How does it work internally?
 * A bounded FIFO, two worker loops and one stop token per worker illustrate dispatch and shutdown.
 * This lacks production failure recovery and lifecycle coordination.
 *
 * Step-by-step execution:
 * 1. Start two worker loops.
 * 2. Put jobs followed by one stop token per worker.
 * 3. Join both workers after draining.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: use ThreadPoolExecutor in production.
 *
 * Advantages: Small inputs make correctness easy to check.
 *
 * Disadvantages: Production workloads need independent capacity tests.
 *
 * Common mistakes: Relying on timing to enforce ordering.
 *
 * Interview questions: Build a small worker pool with a bounded queue and orderly stop. Follow-up:
 * How should a production implementation handle worker death and rejection?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [Thread-0] job 2
 * [Thread-0] job 3
 * [Thread-1] job 1
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P14_CustomThreadPoolImplementation {
    public static void main(String[] args) throws Exception {
        // Start two worker loops.
        var jobs = new ArrayBlockingQueue<Runnable>(4);
        Runnable stop = () -> {};
        var workers = new ArrayList<Thread>();
        for (int i = 0; i < 2; i++) workers.add(Thread.ofPlatform().start(() -> {
            try {
                while (true) {
                    Runnable job = jobs.take();
                    if (job == stop) return;
                    job.run();
                }
            } catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
        }));
        try {
            for (int n = 1; n <= 3; n++) {
                int id = n;
                jobs.put(() -> log("job " + id));
            }
        } finally {
            for (Thread worker : workers) jobs.put(stop);
            for (Thread worker : workers) worker.join();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
