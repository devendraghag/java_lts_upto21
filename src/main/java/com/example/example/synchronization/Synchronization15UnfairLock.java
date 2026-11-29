package com.example.example.synchronization;

import java.util.concurrent.locks.ReentrantLock;

/**
 * An unfair service-desk lock allows a newcomer to acquire ahead of queued callers.
 * Execution: Check the policy, then let two named customers independently acquire and release the
 * desk.
 * Interview point: Barging can improve throughput, but a queued caller can wait longer. A short
 * run cannot prove starvation.
 * Expected output: Fair: false | amy | ben (customer order may vary)
 */
public class Synchronization15UnfairLock {
    private static final ReentrantLock desk = new ReentrantLock(false);

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Fair: " + desk.isFair());
        Runnable visit = () -> {
            desk.lock();
            try {
                System.out.println(Thread.currentThread().getName());
            } finally {
                desk.unlock();
            }
        };
        Thread first = Thread.ofPlatform().name("amy").start(visit);
        Thread second = Thread.ofPlatform().name("ben").start(visit);
        first.join();
        second.join();
    }
}
