package com.example.example.executorservice.module02_architecture;

import java.util.concurrent.*;

/**
 * Topic: Complete Executor Architecture
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Main creates the queue, factory and executor and submits tasks.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * ThreadPoolExecutor constructs a private Worker and passes it to the factory. The factory creates
 * the Thread and the pool starts it.
 * The Worker runs the first task, retrieves later tasks from the queue and calls run on the same
 * thread. Main closes the pool. The last exiting worker can finish termination. Factory and task
 * logs are observations. Worker details describe OpenJDK.
 *
 * Step-by-step execution:
 * 1. Main constructs the task queue, supplies a ThreadFactory and creates the pool.
 * 2. Main submits the first Runnable. The pool creates a private Worker.
 * 3. Worker construction asks the factory for a Thread. The pool starts that thread.
 * 4. The worker invokes the first task. The queue stores the second submission.
 * 5. After release, the worker retrieves the queued task and calls its run method.
 * 6. Main closes the pool. Workers exit when the queue drains and the pool completes termination.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> ThreadPoolExecutor -> Worker -> ThreadFactory -> Thread.start
 *               |                                           |
 *               +-> BlockingQueue <--- getTask <--- worker loop ---> task.run
 * }</pre>
 *
 * Real-world use case: Trace which component owns thread creation.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Interview questions: What controls complete executor architecture in this program? Which part
 * would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] factory received worker Runnable
 * [main] waiting=1
 * [orders-1] queued task
 * </pre>
 * The second task waits until the first releases the only worker.
 */
public class P12_CompleteExecutorArchitectureExample {
    public static void main(String[] args) throws Exception {
        // Main constructs the task queue, supplies a ThreadFactory and creates the pool.
        ThreadFactory factory = worker -> {
            log("factory received worker Runnable");
            return new Thread(worker, "orders-1");
        };
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(2), factory)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            try {
                pool.execute(() -> log("queued task"));
                log("waiting=" + pool.getQueue().size());
            } finally {
                // Let the blocked task finish so the executor can drain.
                release.countDown();
            }
        }
    }

    private static void await(CountDownLatch gate) {
        try {
            if (!gate.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Gate timed out");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
