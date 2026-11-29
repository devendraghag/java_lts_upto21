package com.example.example.executorservice.module10_blockingqueue;

import java.util.List;
import java.util.Comparator;
import java.util.concurrent.*;

/**
 * Topic: Thread Pool With Priority Tasks
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * submit hides each Callable in a RunnableFuture.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * newTaskFor preserves the rank of a priority job. The comparator also handles ordinary tasks
 * safely.
 * The queue ranks marked FutureTasks by job priority. Unmarked Runnable and Callable wrappers
 * receive the lowest priority.
 *
 * Step-by-step execution:
 * 1. Gate the worker.
 * 2. Submit jobs with mixed priorities.
 * 3. Release it and observe queued execution.
 *
 * Architecture diagram:
 * <pre>{@code
 * Producer -> queue -> consumer
 * }</pre>
 *
 * Real-world use case: Buffer work between stages of a pipeline.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Interview questions: Why can ordinary submit break a naive priority executor?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] priority 1
 * [pool-1-thread-1] priority 3
 * [pool-1-thread-1] priority 5
 * [pool-1-thread-1] ordinary submitted action
 * </pre>
 * With the worker gated during submission, queued priorities run in ascending order; ordinary work has lowest priority.
 */
public class P11_ThreadPoolWithPriorityTasks {
    public static void main(String[] args) throws Exception {
        // Gate the worker.
        try (var pool = new PriorityPool()) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            pool.execute(() -> await(release));
            try {
                for (int priority : List.of(5, 1, 3)) {
                    pool.submit(new Job(priority));
                }
                pool.submit(() -> { log("ordinary submitted action"); });
            } finally { release.countDown(); }
        }
    }

    private record Job(int priority) implements Callable<Integer> {
        public Integer call() { log("priority " + priority); return priority; }
    }

    private static final class Prioritized<T> extends FutureTask<T> {
        final int priority;
        Prioritized(Callable<T> job, int priority) { super(job); this.priority = priority; }
    }

    private static final class PriorityPool extends ThreadPoolExecutor {
        PriorityPool() {
            super(1, 1, 0, TimeUnit.SECONDS, new PriorityBlockingQueue<>(3,
                    Comparator.comparingInt(task -> task instanceof Prioritized<?> ranked
                                    ? ranked.priority : Integer.MAX_VALUE)));
        }
        @Override protected <T> RunnableFuture<T> newTaskFor(Callable<T> job) {
            return job instanceof Job ranked
                        ? new Prioritized<>(job, ranked.priority())
                        : super.newTaskFor(job);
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
