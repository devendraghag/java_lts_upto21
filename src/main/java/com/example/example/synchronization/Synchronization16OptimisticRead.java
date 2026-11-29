package com.example.example.synchronization;

import java.util.concurrent.locks.StampedLock;

/**
 * An optimistic read samples a delivery count before checking whether a writer intervened.
 * Execution: Sample the count, simulate a delivery between sample and validation, then retry
 * safely.
 * Interview point: Readers usually avoid blocking; a failed validation requires reading again
 * under a real read lock.
 * Expected output: Delivered: 1
 */
public class Synchronization16OptimisticRead {
    private static final StampedLock gate = new StampedLock();
    private static int delivered;

    public static void main(String[] args) {
        long stamp = gate.tryOptimisticRead();
        int snapshot = delivered;
        long write = gate.writeLock();
        try {
            delivered++;
        } finally {
            gate.unlockWrite(write);
        }
        if (!gate.validate(stamp)) {
            long read = gate.readLock();
            try {
                snapshot = delivered;
            } finally {
                gate.unlockRead(read);
            }
        }
        System.out.println("Delivered: " + snapshot);
    }
}
