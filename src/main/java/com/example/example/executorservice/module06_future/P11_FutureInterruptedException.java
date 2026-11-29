package com.example.example.executorservice.module06_future;

import java.util.concurrent.*;

/**
 * Topic: Future Interrupted Exception
 *
 * Difficulty: Intermediate
 *
 * What is it?
 * Interrupting a thread in get ends that wait.
 *
 * Why do we need it?
 * Coordinate a reproducible interleaving between a caller and its workers.
 *
 * How does it work internally?
 * The producer retains its separate cancellation state.
 *
 * Step-by-step execution:
 * 1. Start a separate thread waiting on get.
 * 2. Interrupt and join the waiter.
 * 3. Release the unaffected producer.
 *
 * Architecture diagram:
 * <pre>{@code
 * Caller -> Future -> completion state -> result
 * }</pre>
 *
 * Real-world use case: Coordinate an asynchronous lookup.
 *
 * Advantages: A synchronization point makes the intended observation repeatable.
 *
 * Disadvantages: The group can stall when a required participant cannot run.
 *
 * Common mistakes: Using an arbitrary sleep as evidence that another task has started.
 *
 * Interview questions: Does interrupting a waiter cancel the producer?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [Thread-0] wait interrupted
 * [main] ready
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P11_FutureInterruptedException {
    public static void main(String[] args) throws Exception {
        // Start a separate thread waiting on get.
        try (var pool = Executors.newFixedThreadPool(2)) {
            // Keep the current work in flight until the observation is complete.
            var release = new CountDownLatch(1);
            var task = pool.submit(() -> { await(release); return "ready"; });
            var waiter = Thread.ofPlatform().start(() -> {
                try { task.get(); }
                catch (InterruptedException stopped) { Thread.currentThread().interrupt(); log("wait interrupted"); }
                catch (ExecutionException failed) { throw new IllegalStateException(failed.getCause()); }
            });
            waiter.interrupt();
            waiter.join();
            // Let the blocked task finish so the executor can drain.
            release.countDown();
            log(task.get());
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
