package com.example.example.executorservice.module09_threadpoolexecutor;

import java.util.concurrent.*;

/**
 * Topic: After Execute Hook
 *
 * Difficulty: Advanced
 *
 * What is it?
 * afterExecute receives uncaught failures from execute.
 *
 * Why do we need it?
 * Limit concurrent and waiting orders.
 *
 * How does it work internally?
 * FutureTask captures failures internally so the hook can receive null.
 *
 * Step-by-step execution:
 * 1. Override afterExecute.
 * 2. Run a successful task.
 * 3. Inspect the hook's Throwable.
 *
 * Architecture diagram:
 * <pre>{@code
 * Submit -> core -> queue -> extra worker -> rejection
 * }</pre>
 *
 * Real-world use case: Limit concurrent and waiting orders.
 *
 * Advantages: Separate limits control service capacity and backlog.
 *
 * Disadvantages: Small capacity makes rejection more likely during bursts.
 *
 * Common mistakes: Expecting the maximum size to be reached before queueing.
 *
 * Interview questions: Why can afterExecute see a null error after a failed submission?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] task body
 * [pool-1-thread-1] after failure=null
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P13_AfterExecuteHook {
    public static void main(String[] args) throws Exception {
        // Override afterExecute.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>()) {
            @Override protected void afterExecute(Runnable task, Throwable failure) { log("after failure=" + failure); }
        }) {
            pool.execute(() -> log("task body"));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
