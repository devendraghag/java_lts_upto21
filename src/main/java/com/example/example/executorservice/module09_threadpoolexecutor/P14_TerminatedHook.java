package com.example.example.executorservice.module09_threadpoolexecutor;

import java.util.concurrent.*;

/**
 * Topic: Terminated Hook
 *
 * Difficulty: Advanced
 *
 * What is it?
 * terminated runs once as the executor changes from tidying to terminated.
 *
 * Why do we need it?
 * Limit concurrent and waiting orders.
 *
 * How does it work internally?
 * terminated runs once as the executor changes from tidying to terminated.
 *
 * Step-by-step execution:
 * 1. Install the termination hook.
 * 2. Dispatch and drain work.
 * 3. Observe the final callback.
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
 * Interview questions: What controls terminated hook in this program? Which part would you change
 * for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] task body
 * [pool-1-thread-1] termination hook
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P14_TerminatedHook {
    public static void main(String[] args) throws Exception {
        // Install the termination hook.
        try (var pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>()) {
            @Override protected void terminated() { log("termination hook"); }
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
