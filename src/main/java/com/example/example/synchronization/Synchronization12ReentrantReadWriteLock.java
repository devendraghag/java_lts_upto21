package com.example.example.synchronization;

import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * A catalog writer can downgrade to a read lock before releasing its write lock.
 * Execution: Update stock, acquire read ownership while writing, release write ownership, then
 * inspect stock.
 * Interview point: Downgrading preserves a consistent view; attempting to upgrade a held read lock
 * can block indefinitely.
 * Expected output: Stock: 4
 */
public class Synchronization12ReentrantReadWriteLock {
    private static final ReentrantReadWriteLock catalog = new ReentrantReadWriteLock();
    private static int stock;

    public static void main(String[] args) {
        catalog.writeLock().lock();
        try {
            stock = 4;
            catalog.readLock().lock();
        } finally {
            catalog.writeLock().unlock();
        }
        try {
            System.out.println("Stock: " + stock);
        } finally {
            catalog.readLock().unlock();
        }
    }
}
