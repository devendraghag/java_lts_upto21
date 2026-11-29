package com.example.example.executorservice.module05_runnable_callable;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Multiple Callable Tasks
 *
 * Difficulty: Beginner
 *
 * What is it?
 * invokeAll returns a Future for each Callable in input order.
 *
 * Why do we need it?
 * Collect independent batch results in input order.
 *
 * How does it work internally?
 * invokeAll returns a Future for each Callable in input order.
 *
 * Step-by-step execution:
 * 1. Prepare two calculations.
 * 2. Invoke both as a group.
 * 3. Read both answers.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task definition -> executor -> run / call
 * }</pre>
 *
 * Real-world use case: Represent background work as a value or side effect.
 *
 * Advantages: One call establishes a group completion boundary.
 *
 * Disadvantages: A slow member can delay access to the returned group.
 *
 * Common mistakes: Assuming each Future succeeded because invokeAll returned.
 *
 * Interview questions: What controls multiple callable tasks in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 2
 * [main] 3
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P10_MultipleCallableTasks {
    public static void main(String[] args) throws Exception {
        // Prepare two calculations.
        try (var pool = Executors.newFixedThreadPool(2)) {
            List<Callable<Integer>> tasks = List.of(() -> 2, () -> 3);
            for (var answer : pool.invokeAll(tasks)) log(answer.get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
