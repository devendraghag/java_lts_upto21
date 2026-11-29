package com.example.example.synchronization;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * An atomic flag allows one worker at a time to enter a short bookkeeping section.
 * Execution: Each worker tries to claim the flag, updates the tally on success, and releases in
 * finally.
 * Interview point: Spinning consumes CPU and lacks fairness or reentrancy. Limit attempts and fall
 * back when the gate stays busy.
 * Expected output: Recorded: 2 (may be 1 if a worker exhausts its budget)
 */
public class Synchronization71SpinLock {
    private static final AtomicBoolean busy = new AtomicBoolean();
    private static int recorded;

    private static void tryRecord() {
        for (int attempt = 0; attempt < 1000; attempt++) {
            if (busy.compareAndSet(false, true)) {
                try {
                    recorded++;
                } finally {
                    busy.set(false);
                }
                return;
            }
            Thread.onSpinWait();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread first = Thread.ofPlatform().name("eastDesk").start(Synchronization71SpinLock::tryRecord);
        Thread second = Thread.ofPlatform().name("westDesk").start(Synchronization71SpinLock::tryRecord);
        first.join();
        second.join();
        System.out.println("Recorded: " + recorded);
    }
}
