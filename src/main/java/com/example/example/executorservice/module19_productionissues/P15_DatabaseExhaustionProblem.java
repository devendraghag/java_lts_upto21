package com.example.example.executorservice.module19_productionissues;

import java.util.concurrent.*;

/**
 * Topic: Database Exhaustion Problem
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Holding the only simulated connection makes checkout time out.
 *
 * Why do we need it?
 * Protect a small number of database connections or partner slots.
 *
 * How does it work internally?
 * In production compare checkout waits, leaks and query duration.
 *
 * Step-by-step execution:
 * 1. Reserve the only simulated connection.
 * 2. Attempt a timed checkout.
 * 3. Observe failure and release the reservation.
 *
 * Architecture diagram:
 * <pre>{@code
 * Small workload -> constrained resource -> symptom -> diagnosis
 * }</pre>
 *
 * Real-world use case: Diagnose service stalls using bounded reproductions.
 *
 * Advantages: Permits separate allowed resource concurrency from thread count.
 *
 * Disadvantages: An unbounded number of callers can still wait for permits.
 *
 * Common mistakes: Releasing a permit when acquisition failed. Holding the only simulated
 * connection makes checkout time out. In production compare checkout waits, leaks and query
 * duration.
 *
 * Measure connection checkout time, active connections and query duration together. Workers
 * waiting for checkout while all permits are held point to the resource pool. Bound concurrent
 * queries and release connections in finally.
 *
 * Interview questions: Which metrics distinguish exhausted connections from insufficient workers?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] query obtained connection=false
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P15_DatabaseExhaustionProblem {
    public static void main(String[] args) throws Exception {
        // Reserve the only simulated connection.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var connection = new Semaphore(1);
            connection.acquire();
            try {
                var query = pool.submit(() -> connection.tryAcquire(25, TimeUnit.MILLISECONDS));
                boolean acquired = query.get();
                log("query obtained connection=" + acquired);
                if (acquired) connection.release();
            } finally { connection.release(); }
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
