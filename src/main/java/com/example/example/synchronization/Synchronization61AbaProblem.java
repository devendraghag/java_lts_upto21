package com.example.example.synchronization;

import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicStampedReference;

/**
 * A stock state can change from A to B to A while a reader still holds its original observation.
 * Execution: Observe A, replay two transitions, and compare stale CAS results with and without a
 * version.
 * Interview point: Plain CAS misses that history. A stamp detects intervening changes if writers
 * advance it and avoid stamp reuse.
 * Expected output: Plain accepted: true | Stamped accepted: false
 */
public class Synchronization61AbaProblem {
    public static void main(String[] args) {
        AtomicReference<String> plain = new AtomicReference<>("A");
        String seen = plain.get();
        plain.set("B");
        plain.set("A");
        System.out.println("Plain accepted: " + plain.compareAndSet(seen, "C"));

        AtomicStampedReference<String> versioned = new AtomicStampedReference<>("A", 0);
        int[] stamp = new int[1];
        seen = versioned.get(stamp);
        versioned.set("B", 1);
        versioned.set("A", 2);
        System.out.println("Stamped accepted: " + versioned.compareAndSet(seen, "C", stamp[0], 3));
    }
}
