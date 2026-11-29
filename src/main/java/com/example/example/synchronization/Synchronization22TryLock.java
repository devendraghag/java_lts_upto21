package com.example.example.synchronization;

import java.util.concurrent.locks.ReentrantLock;

/**
 * A customer tries to acquire a service desk without waiting.
 * Execution: Hold the desk while a named customer makes one bounded attempt, then release it.
 * Interview point: Avoids blocking, but continuous retries waste CPU.
 * Expected output: Desk busy
 */
public class Synchronization22TryLock {
    private static final ReentrantLock lock = new ReentrantLock();

    public static void main(String[] args) throws InterruptedException {
        lock.lock();
        try {
            Thread customer = Thread.ofPlatform().name("customer").start(() -> {
                if (lock.tryLock()) {
                    try {
                        System.out.println("Got desk");
                    } finally {
                        lock.unlock();
                    }
                } else {
                    System.out.println("Desk busy");
                }
            });
            customer.join();
        } finally {
            lock.unlock();
        }
    }
}
