package com.example.example.executorservice.module13_threadsafety;

import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.*;

/**
 * Topic: Deadlock Problem
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Opposite acquisition orders create a cycle.
 *
 * Why do we need it?
 * Collect independent batch results in input order.
 *
 * How does it work internally?
 * Timed second-lock attempts break the cycle. A thread dump shows the competing owners.
 * Use the same global order at every call site.
 *
 * Step-by-step execution:
 * 1. Take opposite first locks.
 * 2. Meet at a barrier.
 * 3. Use finite second-lock attempts to break the cycle.
 *
 * Architecture diagram:
 * <pre>{@code
 * Task A / Task B -> shared state -> observation
 * }</pre>
 *
 * Real-world use case: Protect shared application state under load.
 *
 * Advantages: One call establishes a group completion boundary.
 *
 * Disadvantages: A slow member can delay access to the returned group.
 *
 * Common mistakes: Assuming each Future succeeded because invokeAll returned.
 *
 * Interview questions: How can you reproduce lock deadlock without hanging the JVM?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] obtained both=false
 * [main] obtained both=true
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P08_DeadlockProblem {
    public static void main(String[] args) throws Exception {
        // Take opposite first locks.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var left = new ReentrantLock();
            var right = new ReentrantLock();
            var bothHolding = new CyclicBarrier(2);
            Callable<Boolean> a = () -> acquire(left, right, bothHolding);
            Callable<Boolean> b = () -> acquire(right, left, bothHolding);
            for (var result : pool.invokeAll(List.of(a, b))) log("obtained both=" + result.get());
        }
    }

    private static boolean acquire(ReentrantLock first, ReentrantLock second, CyclicBarrier meeting) throws Exception {
        first.lock();
        try {
            meeting.await(2, TimeUnit.SECONDS);
            if (!second.tryLock(50, TimeUnit.MILLISECONDS)) return false;
            try { return true; } finally { second.unlock(); }
        } finally { first.unlock(); }
    }


    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
