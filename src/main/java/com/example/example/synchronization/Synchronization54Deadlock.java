package com.example.example.synchronization;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Opposite acquisition orders can leave two transfer clerks each waiting for the other account.
 * Execution: Each clerk holds a different account. A pair of latches keeps both held during both
 * probes. Then acquire in order.
 * Interview point: This simulation detects a cycle with nonblocking attempts. A common lock order
 * prevents the circular wait.
 * Expected output: Blocked probes: 2 | Ordered transfer complete
 */
public class Synchronization54Deadlock {
    private static final ReentrantLock a = new ReentrantLock();
    private static final ReentrantLock b = new ReentrantLock();
    private static final CountDownLatch holding = new CountDownLatch(2);
    private static final CountDownLatch tested = new CountDownLatch(2);
    private static final AtomicInteger blocked = new AtomicInteger();

    private static void probe(ReentrantLock own, ReentrantLock other) {
        own.lock();
        try {
            try {
                holding.countDown();
                if (!holding.await(3, TimeUnit.SECONDS)) {
                    return;
                }
                if (other.tryLock()) {
                    try {
                        System.out.println("Second account available");
                    } finally {
                        other.unlock();
                    }
                } else {
                    blocked.incrementAndGet();
                }
                tested.countDown();
                tested.await(3, TimeUnit.SECONDS);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
        } finally {
            own.unlock();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread first = Thread.ofPlatform().name("A-to-B").start(() -> probe(a, b));
        Thread second = Thread.ofPlatform().name("B-to-A").start(() -> probe(b, a));
        first.join();
        second.join();
        System.out.println("Blocked probes: " + blocked.get());
        a.lock();
        try {
            b.lock();
            try {
                System.out.println("Ordered transfer complete");
            } finally {
                b.unlock();
            }
        } finally {
            a.unlock();
        }
    }
}
