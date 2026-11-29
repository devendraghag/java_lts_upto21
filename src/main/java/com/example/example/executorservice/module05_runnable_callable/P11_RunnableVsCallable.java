package com.example.example.executorservice.module05_runnable_callable;

import java.util.concurrent.*;

/**
 * Topic: Runnable Vs Callable
 *
 * Difficulty: Beginner
 *
 * What is it?
 * execute accepts Runnable only.
 *
 * Why do we need it?
 * Represent background work as a value or side effect.
 *
 * How does it work internally?
 * submit adapts a Callable into a runnable FutureTask.
 *
 * Step-by-step execution:
 * 1. Dispatch a side effect.
 * 2. Submit a calculation.
 * 3. Compare their outcomes.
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
 * Interview questions: Why does execute reject a bare Callable at compile time?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] saved
 * [main] 2
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P11_RunnableVsCallable {
    public static void main(String[] args) throws Exception {
        // Dispatch a side effect.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Runnable write = () -> log("saved");
            Callable<Integer> count = () -> 2;
            pool.execute(write);
            log(pool.submit(count).get());
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
