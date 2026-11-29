package com.example.example.synchronization;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * The Lock interface lets an order recorder use an interchangeable exclusive lock.
 * Execution: Both clerks call record; each locks, increments, and unlocks in finally.
 * Interview point: Explicit locking supports flexible acquisition, but the caller must release it.
 * Expected output: Orders: 2
 */
public class Synchronization09LockInterface {
    private static final Lock lock = new ReentrantLock();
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
        Thread first = Thread.ofPlatform().name("eastDesk").start(Synchronization09LockInterface::record);
        Thread second = Thread.ofPlatform().name("westDesk").start(Synchronization09LockInterface::record);
        first.join();
        second.join();
        System.out.println("Orders: " + orders);
    }
}
