package com.example.example.synchronization;

import java.util.concurrent.CountDownLatch;

/**
 * A warehouse waiter may wake before goods exist and must check the predicate again.
 * Execution: Use latches to observe two wait attempts. Wake once with no goods, then publish goods
 * and notify again.
 * Interview point: The first notification deliberately simulates an unhelpful wakeup. True
 * spurious wakeups cannot be forced.
 * Expected output: Parcel collected
 */
public class Synchronization63SpuriousWakeup {
    private static final Object monitor = new Object();
    private static boolean ready;
    private static final CountDownLatch firstWait = new CountDownLatch(1);
    private static final CountDownLatch retry = new CountDownLatch(1);

    private static void collect() {
        try {
            synchronized (monitor) {
                int attempts = 0;
                while (!ready) {
                    if (attempts++ == 0) {
                        firstWait.countDown();
                    } else {
                        retry.countDown();
                    }
                    monitor.wait();
                }
                System.out.println("Parcel collected");
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread receiver = Thread.ofPlatform().name("receiver").start(Synchronization63SpuriousWakeup::collect);
        firstWait.await();
        synchronized (monitor) {
            monitor.notifyAll(); // No parcel yet.
        }
        retry.await();
        synchronized (monitor) {
            ready = true;
            monitor.notifyAll();
        }
        receiver.join();
    }
}
