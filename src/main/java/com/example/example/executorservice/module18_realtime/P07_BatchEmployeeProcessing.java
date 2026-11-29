package com.example.example.executorservice.module18_realtime;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.*;

/**
 * Topic: Batch Employee Processing
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A batch collects one result per employee.
 *
 * Why do we need it?
 * Create one callable per employee.
 *
 * How does it work internally?
 * Inspect each Future when partial failure is possible.
 *
 * Step-by-step execution:
 * 1. Create one callable per employee.
 * 2. Invoke the batch.
 * 3. Read results in input order.
 *
 * Architecture diagram:
 * <pre>{@code
 * Employee batch -> task per employee -> Future list -> ordered results
 * }</pre>
 *
 * Real-world use case: Process service requests with explicit resource limits.
 *
 * Advantages: One call establishes a group completion boundary.
 *
 * Disadvantages: A slow member can delay access to the returned group.
 *
 * Common mistakes: Assuming each Future succeeded because invokeAll returned.
 *
 * Employee actions can overlap while results stay in input order. A timed invokeAll can cancel
 * outstanding employees. Record individual failures so a retry need not repeat the entire
 * batch.
 *
 * Interview questions: What controls batch employee processing in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] Asha: processed
 * [main] Ravi: processed
 * [main] Mina: processed
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P07_BatchEmployeeProcessing {
    public static void main(String[] args) throws Exception {
        // Create one callable per employee.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var batch = new ArrayList<Callable<String>>();
            for (String employee : List.of("Asha", "Ravi", "Mina")) batch.add(() -> employee + ": processed");
            for (var result : pool.invokeAll(batch)) log(result.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
