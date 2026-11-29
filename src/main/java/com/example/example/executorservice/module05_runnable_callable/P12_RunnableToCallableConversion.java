package com.example.example.executorservice.module05_runnable_callable;

import java.util.concurrent.*;

/**
 * Topic: Runnable To Callable Conversion
 *
 * Difficulty: Beginner
 *
 * What is it?
 * Executors.callable runs the original action and returns a predefined success value.
 *
 * Why do we need it?
 * Represent background work as a value or side effect.
 *
 * How does it work internally?
 * Executors.callable runs the original action and returns a predefined success value.
 *
 * Step-by-step execution:
 * 1. Define the original Runnable.
 * 2. Adapt it with a fixed result.
 * 3. Submit the adapter and read the result.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task definition -> executor -> run / call
 * }</pre>
 *
 * Real-world use case: Represent background work as a value or side effect.
 *
 * Advantages: Task logic stays independent of thread management.
 *
 * Disadvantages: Checked failures must fit the functional interface.
 *
 * Common mistakes: Using execute with a bare Callable fails to compile.
 *
 * Interview questions: What controls runnable to callable conversion in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] saved
 * [main] ok
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P12_RunnableToCallableConversion {
    public static void main(String[] args) throws Exception {
        // Define the original Runnable.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Runnable write = () -> log("saved");
            Callable<String> adapted = Executors.callable(write, "ok");
            log(pool.submit(adapted).get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
