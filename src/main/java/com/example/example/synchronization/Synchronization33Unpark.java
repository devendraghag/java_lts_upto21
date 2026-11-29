package com.example.example.synchronization;

import java.util.concurrent.locks.LockSupport;

/**
 * unpark supplies a permit to a specific live courier, even before it calls park.
 * Execution: Start the courier, publish its dispatch flag, then send a permit directly to that
 * thread.
 * Interview point: Useful for handoffs; each thread can hold at most one pending permit.
 * Expected output: Courier released
 */
public class Synchronization33Unpark {
    private static volatile boolean dispatched;

    public static void main(String[] args) throws InterruptedException {
        Thread courier = Thread.ofPlatform().name("courier").start(() -> {
            do {
                LockSupport.park();
                if (Thread.currentThread().isInterrupted()) {
                    return;
                }
            } while (!dispatched);
            System.out.println("Courier released");
        });
        dispatched = true;
        LockSupport.unpark(courier);
        courier.join();
    }
}
