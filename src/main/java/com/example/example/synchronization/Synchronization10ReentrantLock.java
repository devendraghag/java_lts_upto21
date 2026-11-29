package com.example.example.synchronization;

import java.util.concurrent.locks.ReentrantLock;

/**
 * A cashier can reacquire a ReentrantLock already held by that thread.
 * Execution: Acquire at checkout, acquire again for the receipt, and inspect the hold count after
 * release.
 * Interview point: Nested calls are safe; every acquisition needs its own matching unlock.
 * Expected output: Receipt hold count: 2 | After checkout: 0
 */
public class Synchronization10ReentrantLock {
    private static final ReentrantLock lock = new ReentrantLock();

    public static void main(String[] args) {
        lock.lock();
        try {
            lock.lock();
            try {
                System.out.println("Receipt hold count: " + lock.getHoldCount());
            } finally {
                lock.unlock();
            }
        } finally {
            lock.unlock();
        }
        System.out.println("After checkout: " + lock.getHoldCount());
    }
}
