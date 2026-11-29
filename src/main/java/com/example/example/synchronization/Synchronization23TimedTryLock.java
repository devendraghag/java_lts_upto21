package com.example.example.synchronization;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * A customer waits up to a time budget for a service desk.
 * Execution: Hold the desk while a named customer makes one bounded attempt, then release it.
 * Interview point: A timeout bounds waiting but the caller needs a fallback policy.
 * Expected output: Desk busy
 */
public class Synchronization23TimedTryLock {
    private static final ReentrantLock lock = new ReentrantLock();

    public static void main(String[] args) throws InterruptedException {
        lock.lock();
        try {
            Thread customer = Thread.ofPlatform().name("customer").start(() -> {
                try {
                    if (lock.tryLock(50, TimeUnit.MILLISECONDS)) {
                        try {
                            System.out.println("Got desk");
                        } finally {
                            lock.unlock();
                        }
                    } else {
                        System.out.println("Desk busy");
                    }
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
            });
            customer.join();
        } finally {
            lock.unlock();
        }
    }
}
