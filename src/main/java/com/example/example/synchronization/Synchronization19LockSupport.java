package com.example.example.synchronization;

import java.util.concurrent.locks.LockSupport;

/**
 * LockSupport manages a single parking permit for the courier.
 * Execution: Start the courier, publish permission, then unpark it. The loop also handles an early
 * or spurious return.
 * Interview point: An early unpark is remembered, but permits do not accumulate. Publish data
 * separately with volatile.
 * Expected output: Courier dispatched
 */
public class Synchronization19LockSupport {
    private static volatile boolean dispatched;

    public static void main(String[] args) throws InterruptedException {
        Thread courier = Thread.ofPlatform().name("courier").start(() -> {
            while (!dispatched) {
                LockSupport.park();
                if (Thread.currentThread().isInterrupted()) {
                    return;
                }
            }
            System.out.println("Courier dispatched");
        });
        dispatched = true;
        LockSupport.unpark(courier);
        courier.join();
    }
}
