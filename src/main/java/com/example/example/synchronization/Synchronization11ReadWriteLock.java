package com.example.example.synchronization;

import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * A catalog uses the ReadWriteLock interface for shared reads and exclusive updates.
 * Execution: Publish a price under the write lock, then read it under the read lock.
 * Interview point: Concurrent readers benefit read-heavy workloads; coordinating two lock modes
 * adds overhead.
 * Expected output: Price: 50
 */
public class Synchronization11ReadWriteLock {
    private static final ReadWriteLock catalog = new ReentrantReadWriteLock();
    private static int price;

    public static void main(String[] args) {
        catalog.writeLock().lock();
        try {
            price = 50;
        } finally {
            catalog.writeLock().unlock();
        }
        catalog.readLock().lock();
        try {
            System.out.println("Price: " + price);
        } finally {
            catalog.readLock().unlock();
        }
    }
}
