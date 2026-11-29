package com.example.example.executorservice.module02_architecture;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Executor Runtime Class
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * A factory return type hides the runtime class.
 *
 * Why do we need it?
 * Trace which component owns thread creation.
 *
 * How does it work internally?
 * ScheduledThreadPoolExecutor extends ThreadPoolExecutor. ForkJoinPool uses its own work-stealing
 * implementation.
 *
 * Step-by-step execution:
 * 1. Create four factory products.
 * 2. Print their runtime classes.
 * 3. Release each service.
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
 * Interview questions: What controls executor runtime class in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] java.util.concurrent.ThreadPoolExecutor
 * [main] java.util.concurrent.Executors$AutoShutdownDelegatedExecutorService
 * [main] java.util.concurrent.ScheduledThreadPoolExecutor
 * [main] java.util.concurrent.ForkJoinPool
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P06_ExecutorRuntimeClassExample {
    public static void main(String[] args) throws Exception {
        // Create four factory products.
        try (var fixed = Executors.newFixedThreadPool(1);
             var serial = Executors.newSingleThreadExecutor();
             var scheduled = Executors.newScheduledThreadPool(1);
             var stealing = Executors.newWorkStealingPool(2)) {
            for (var service : List.of(fixed, serial, scheduled, stealing)) log(service.getClass().getName());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
