package com.example.example.synchronization;

import java.util.concurrent.locks.StampedLock;

/**
 * StampedLock issues a stamp identifying a lock acquisition on a warehouse stock count.
 * Execution: Take a write stamp to replenish stock, then take a read stamp to inspect it.
 * Interview point: It offers several access modes but is non-reentrant. Use the matching stamp to
 * unlock.
 * Expected output: Stock: 5
 */
public class Synchronization13StampedLock {
    private static final StampedLock gate = new StampedLock();
    private static int stock;

    public static void main(String[] args) {
        long write = gate.writeLock();
        try {
            stock += 5;
        } finally {
            gate.unlockWrite(write);
        }
        long read = gate.readLock();
        try {
            System.out.println("Stock: " + stock);
        } finally {
            gate.unlockRead(read);
        }
    }
}
