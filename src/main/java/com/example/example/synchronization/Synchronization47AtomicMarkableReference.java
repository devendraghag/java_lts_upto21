package com.example.example.synchronization;

import java.util.concurrent.atomic.AtomicMarkableReference;

/**
 * A catalog couples an item reference to a boolean deletion mark.
 * Execution: Read a consistent pair, perform a conditional update, inspect the marker, then reset
 * the pair.
 * Interview point: Both parts change atomically. A boolean mark is useful for logical deletion but
 * cannot count intermediate changes.
 * Expected output: Before: item | Updated: true | archived: true | Reset: item
 */
public class Synchronization47AtomicMarkableReference {
    public static void main(String[] args) {
        AtomicMarkableReference<String> entry = new AtomicMarkableReference<>("item", false);
        boolean[] marker = new boolean[1];
        String item = entry.get(marker);
        System.out.println("Before: " + item);
        boolean updated = entry.compareAndSet(item, "packed", marker[0], true);
        System.out.println("Updated: " + updated);
        System.out.println("archived: " + entry.isMarked());
        entry.attemptMark(entry.getReference(), false);
        // Weak CAS is best-effort; a later set establishes the final pair unconditionally.
        entry.weakCompareAndSet("packed", item, false, false);
        entry.set(item, false);
        System.out.println("Reset: " + entry.getReference());
    }
}
