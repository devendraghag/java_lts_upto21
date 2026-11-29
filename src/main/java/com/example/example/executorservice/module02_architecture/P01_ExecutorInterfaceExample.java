package com.example.example.executorservice.module02_architecture;

import java.util.concurrent.*;

/**
 * Topic: Executor Interface
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Executor promises only execute.
 *
 * Why do we need it?
 * Trace which component owns thread creation.
 *
 * How does it work internally?
 * A valid implementation can execute synchronously on the caller.
 *
 * Step-by-step execution:
 * 1. Implement execute by calling run.
 * 2. Dispatch a logging task.
 * 3. Inspect the caller name.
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
 * Interview questions: Must an Executor run asynchronously?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] inline
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P01_ExecutorInterfaceExample {
    public static void main(String[] args) throws Exception {
        // Implement execute by calling run.
        Executor direct = Runnable::run;
        direct.execute(() -> log("inline"));
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
