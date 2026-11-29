package com.example.example.synchronization;

import java.util.concurrent.locks.ReentrantLock;

/**
 * unlock() releases an invoice lock even when processing fails if it is called in finally.
 * Execution: Reject an invoice while locked, release in finally, then inspect ownership.
 * Interview point: Only the owning thread may unlock a ReentrantLock. Forgetting finally can block
 * later callers.
 * Expected output: Invalid invoice | Locked: false
 */
public class Synchronization21UnlockMethod {
    private static final ReentrantLock lock = new ReentrantLock();

    public static void main(String[] args) {
        try {
            lock.lock();
            try {
                throw new IllegalArgumentException("Invalid invoice");
            } finally {
                lock.unlock();
            }
        } catch (IllegalArgumentException invalid) {
            System.out.println(invalid.getMessage());
        }
        System.out.println("Locked: " + lock.isLocked());
    }
}
