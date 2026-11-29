package com.example.example.synchronization;

import java.util.concurrent.locks.ReentrantLock;

/**
 * A fair service-desk lock favors the longest-waiting queued caller.
 * Execution: Check the policy, then let two named customers independently acquire and release the
 * desk.
 * Interview point: Queue preference can reduce throughput; thread scheduling and untimed tryLock
 * do not guarantee FIFO.
 * Expected output: Fair: true | amy | ben (customer order may vary)
 */
public class Synchronization14FairLock {
    private static final ReentrantLock desk = new ReentrantLock(true);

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
