package com.example.example.synchronization;

import java.util.concurrent.locks.LockSupport;

/**
 * park lets an idle courier suspend until it may proceed.
 * Execution: Start the courier, publish permission, then unpark it. The loop also handles an early
 * or spurious return.
 * Interview point: A volatile predicate handles spurious returns; checking interrupt status avoids
 * spinning on cancellation.
 * Expected output: Courier dispatched
 */
public class Synchronization32Park {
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
