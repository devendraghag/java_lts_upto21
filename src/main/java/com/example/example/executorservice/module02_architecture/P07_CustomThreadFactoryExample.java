package com.example.example.executorservice.module02_architecture;

import java.util.concurrent.*;

/**
 * Topic: Custom Thread Factory
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * The factory constructs an unstarted Thread for the executor.
 *
 * Why do we need it?
 * Trace which component owns thread creation.
 *
 * How does it work internally?
 * The pool starts it.
 *
 * Step-by-step execution:
 * 1. Supply a naming factory.
 * 2. Submit one task.
 * 3. Inspect the actual worker name.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> executor -> Worker -> task
 * }</pre>
 *
 * Real-world use case: Trace which component owns thread creation.
 *
 * Advantages: Public hooks and metrics expose pool behavior.
 *
 * Disadvantages: Runtime classes may differ across JDKs.
 *
 * Common mistakes: Casting every factory result to ThreadPoolExecutor can fail.
 *
 * Interview questions: Who starts the Thread returned by a factory?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [billing-1] named worker
 * </pre>
 * Only one observation is printed. Thread identity and measured values can vary.
 */
public class P07_CustomThreadFactoryExample {
    public static void main(String[] args) throws Exception {
        // Supply a naming factory.
        try (var pool = Executors.newFixedThreadPool(1, Thread.ofPlatform().name("billing-", 1).factory())) {
            pool.submit(() -> log("named worker")).get();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
