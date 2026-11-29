package com.example.example.executorservice.module02_architecture;

import java.util.concurrent.*;

/**
 * Topic: Abstract Executor Service
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * AbstractExecutorService implements submit by building a RunnableFuture and delegating to
 * execute.
 *
 * Why do we need it?
 * Trace which component owns thread creation.
 *
 * How does it work internally?
 * AbstractExecutorService implements submit by building a RunnableFuture and delegating to
 * execute.
 *
 * Step-by-step execution:
 * 1. Refer to the pool through its abstract base.
 * 2. Use inherited submit.
 * 3. Retrieve the stored string.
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
 * Interview questions: Which class normally implements submit for a ThreadPoolExecutor?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] inherited submit
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P04_AbstractExecutorServiceExample {
    public static void main(String[] args) throws Exception {
        // Refer to the pool through its abstract base.
        try (AbstractExecutorService service = configured()) {
            log(service.submit(() -> "inherited submit").get());
        }
    }

    private static ThreadPoolExecutor configured() {
        return new ThreadPoolExecutor(2, 4, 60, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(3), new ThreadPoolExecutor.AbortPolicy());
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
