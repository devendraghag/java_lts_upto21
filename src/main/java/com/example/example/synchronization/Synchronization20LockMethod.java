package com.example.example.synchronization;

import java.util.concurrent.locks.ReentrantLock;

/**
 * lock() waits for exclusive access before a clerk updates the ledger.
 * Execution: Two clerks acquire the lock, record orders, and release it before the ledger is read.
 * Interview point: Blocking acquisition has no timeout; interruption does not cancel a pending
 * lock().
 * Expected output: Orders: 2
 */
public class Synchronization20LockMethod {
    private static final ReentrantLock lock = new ReentrantLock();
    private static int orders;

    private static void record() {
        lock.lock();
        try {
            orders++;
        } finally {
            lock.unlock();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread first = Thread.ofPlatform().name("eastDesk").start(Synchronization20LockMethod::record);
        Thread second = Thread.ofPlatform().name("westDesk").start(Synchronization20LockMethod::record);
        first.join();
        second.join();
        System.out.println("Orders: " + orders);
    }
}
