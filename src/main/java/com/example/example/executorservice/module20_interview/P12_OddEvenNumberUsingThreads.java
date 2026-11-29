package com.example.example.executorservice.module20_interview;

import java.util.concurrent.*;

/**
 * Topic: Odd Even Number Using Threads
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Alternating permits transfer the turn between two workers.
 *
 * Why do we need it?
 * Print odd and even numbers alternately using two workers.
 *
 * How does it work internally?
 * Only the permitted parity prints.
 *
 * Step-by-step execution:
 * 1. Give the odd worker the initial permit.
 * 2. Hand the turn to the other parity after printing.
 * 3. Join both tasks.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> coordinated tasks -> observable answer
 * }</pre>
 *
 * Real-world use case: Alternative: one monitor and a condition loop.
 *
 * Advantages: Permits separate allowed resource concurrency from thread count.
 *
 * Disadvantages: An unbounded number of callers can still wait for permits.
 *
 * Common mistakes: Releasing a permit when acquisition failed.
 *
 * Interview questions: Print odd and even numbers alternately using two workers. Follow-up: Can
 * one pool worker run this solution safely?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [pool-1-thread-1] 1
 * [pool-1-thread-2] 2
 * [pool-1-thread-1] 3
 * [pool-1-thread-2] 4
 * [pool-1-thread-1] 5
 * [pool-1-thread-2] 6
 * [pool-1-thread-1] 7
 * [pool-1-thread-2] 8
 * [pool-1-thread-1] 9
 * [pool-1-thread-2] 10
 * </pre>
 * The permit handoff guarantees numeric order from 1 to 10.
 */
public class P12_OddEvenNumberUsingThreads {
    public static void main(String[] args) throws Exception {
        // Give the odd worker the initial permit.
        try (var pool = Executors.newFixedThreadPool(2)) {
            var odd = new Semaphore(1);
            var even = new Semaphore(0);
            var odds = pool.submit(() -> { printParity(1, odd, even); return null; });
            var evens = pool.submit(() -> { printParity(2, even, odd); return null; });
            odds.get();
            evens.get();
        }
    }

    private static void printParity(int start, Semaphore turn, Semaphore next) throws InterruptedException {
        for (int n = start; n <= 10; n += 2) {
            if (!turn.tryAcquire(2, TimeUnit.SECONDS)) throw new IllegalStateException("turn timed out");
            log(n);
            next.release();
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
