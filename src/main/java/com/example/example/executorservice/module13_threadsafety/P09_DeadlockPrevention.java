package com.example.example.executorservice.module13_threadsafety;

import java.util.concurrent.*;

/**
 * Topic: Deadlock Prevention
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Consistent lock order removes circular wait.
 *
 * Why do we need it?
 * Coordinate access to state shared by concurrent operations.
 *
 * How does it work internally?
 * Order real accounts by an immutable unique ID.
 *
 * Step-by-step execution:
 * 1. Start competing transfers.
 * 2. Acquire both locks in one global order.
 * 3. Check both finish.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task A / Task B -> shared state -> observation
 * }</pre>
 *
 * Real-world use case: Protect shared application state under load.
 *
 * Advantages: A common lock protects the full critical section.
 *
 * Disadvantages: Contention, inconsistent acquisition order or long waits can stall work.
 *
 * Common mistakes: Protecting only a write after reading stale data outside the lock.
 *
 * Interview questions: What controls deadlock prevention in this program? Which assumption about
 * execution would break the example?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-2] transfer complete
 * [pool-1-thread-1] transfer complete
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P09_DeadlockPrevention {
    public static void main(String[] args) throws Exception {
        // Start competing transfers.
        try (var pool = Executors.newFixedThreadPool(2)) {
            Object left = new Object();
            Object right = new Object();
            Runnable transfer = () -> {
                synchronized (left) {
                    synchronized (right) { log("transfer complete"); }
                }
            };
            pool.execute(transfer);
            pool.execute(transfer);
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
