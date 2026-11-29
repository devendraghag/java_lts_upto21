package com.example.example.synchronization;

import java.util.concurrent.locks.ReentrantLock;

/**
 * A report printer competes for the ledger lock when formatting happens inside its critical
 * section.
 * Execution: Probe from another thread while the ledger is held, then release it and probe while
 * formatting a snapshot.
 * Interview point: Copying a small snapshot and formatting outside reduces hold time. A snapshot
 * may become stale.
 * Expected output: While held: false | After snapshot: true
 */
public class Synchronization58LockContention {
    private static final ReentrantLock lock = new ReentrantLock();
    private static int ledger = 42;

    private static void probe(String label) throws InterruptedException {
        Thread printer = Thread.ofPlatform().name("printer").start(() -> {
            boolean acquired = lock.tryLock();
            try {
                System.out.println(label + ": " + acquired);
            } finally {
                if (acquired) {
                    lock.unlock();
                }
            }
        });
        printer.join();
    }

    public static void main(String[] args) throws InterruptedException {
        lock.lock();
        try {
            probe("While held");
        } finally {
            lock.unlock();
        }
        int snapshot;
        lock.lock();
        try {
            snapshot = ledger;
        } finally {
            lock.unlock();
        }
        String report = "Balance " + snapshot;
        probe("After snapshot");
        System.out.println(report);
    }
}
