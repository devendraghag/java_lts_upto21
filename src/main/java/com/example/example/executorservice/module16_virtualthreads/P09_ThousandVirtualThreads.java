package com.example.example.executorservice.module16_virtualthreads;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.*;

/**
 * Topic: Thousand Virtual Threads
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A virtual-thread-per-task executor creates one thread per submitted task.
 *
 * Why do we need it?
 * Collect independent batch results in input order.
 *
 * How does it work internally?
 * One thousand short tasks need no dedicated platform thread each.
 *
 * Step-by-step execution:
 * 1. Create one thousand small tasks.
 * 2. Invoke them on virtual threads.
 * 3. Check the completed count.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task -> virtual thread -> JVM scheduler -> carrier
 * }</pre>
 *
 * Real-world use case: Handle many concurrent blocking requests.
 *
 * Advantages: One call establishes a group completion boundary.
 *
 * Disadvantages: A slow member can delay access to the returned group.
 *
 * Common mistakes: Assuming each Future succeeded because invokeAll returned.
 *
 * Interview questions: What controls thousand virtual threads in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] completed=1000
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P09_ThousandVirtualThreads {
    public static void main(String[] args) throws Exception {
        // Create one thousand small tasks.
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var done = new AtomicInteger();
            var tasks = new ArrayList<Callable<Integer>>();
            for (int i = 0; i < 1000; i++) tasks.add(done::incrementAndGet);
            for (var result : pool.invokeAll(tasks)) result.get();
            log("completed=" + done.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
