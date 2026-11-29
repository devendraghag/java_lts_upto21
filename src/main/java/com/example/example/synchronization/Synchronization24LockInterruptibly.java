package com.example.example.synchronization;

import java.util.concurrent.locks.ReentrantLock;

/**
 * A waiting customer can cancel an interruptible request for the desk.
 * Execution: Hold the desk, start a customer, then interrupt it before releasing the lock.
 * Interview point: Responsive cancellation requires propagating interruption or restoring
 * interrupt status.
 * Expected output: Request cancelled
 */
public class Synchronization24LockInterruptibly {
    private static final ReentrantLock lock = new ReentrantLock();

    public static void main(String[] args) throws InterruptedException {
        lock.lock();
        try {
            Thread customer = Thread.ofPlatform().name("customer").start(() -> {
                try {
                    lock.lockInterruptibly();
                    try {
                        System.out.println("Got desk");
                    } finally {
                        lock.unlock();
                    }
                } catch (InterruptedException cancelled) {
                    Thread.currentThread().interrupt();
                    System.out.println("Request cancelled");
                }
            });
            customer.interrupt();
            customer.join();
        } finally {
            lock.unlock();
        }
    }
}
