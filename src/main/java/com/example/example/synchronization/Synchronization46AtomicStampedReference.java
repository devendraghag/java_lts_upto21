package com.example.example.synchronization;

import java.util.concurrent.atomic.AtomicStampedReference;

/**
 * A warehouse couples an item reference to a version so stale inventory updates can be rejected.
 * Execution: Read a consistent pair, perform a conditional update, inspect the marker, then reset
 * the pair.
 * Interview point: Both parts change atomically. Version reuse or wraparound can defeat ABA
 * detection.
 * Expected output: Before: item | Updated: true | version: 2 | Reset: item
 */
public class Synchronization46AtomicStampedReference {
    public static void main(String[] args) {
        AtomicStampedReference<String> entry = new AtomicStampedReference<>("item", 1);
        int[] marker = new int[1];
        String item = entry.get(marker);
        System.out.println("Before: " + item);
        boolean updated = entry.compareAndSet(item, "packed", marker[0], 2);
        System.out.println("Updated: " + updated);
        System.out.println("version: " + entry.getStamp());
        entry.attemptStamp(entry.getReference(), 1);
        // Weak CAS is best-effort; a later set establishes the final pair unconditionally.
        entry.weakCompareAndSet("packed", item, 1, 1);
        entry.set(item, 1);
        System.out.println("Reset: " + entry.getReference());
    }
}
