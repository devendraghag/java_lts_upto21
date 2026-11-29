package com.example.example.synchronization;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Two meter threads update one plain integer without a happens-before ordering between their
 * updates.
 * Execution: Run two independent writers, then compare their plain and atomic totals.
 * Interview point: A lost update is possible but not guaranteed. Atomic increment protects the
 * tally; join makes final results visible.
 * Expected output: Plain: 20000 (may be lower) | Atomic: 20000
 */
public class Synchronization53DataRace {
    private static int plain;
    private static final AtomicInteger safe = new AtomicInteger();

    public static void main(String[] args) throws InterruptedException {
        Runnable record = () -> {
            for (int i = 0; i < 10_000; i++) {
                plain++; // Deliberate data race for comparison.
                safe.incrementAndGet();
            }
        };
        Thread first = Thread.ofPlatform().name("east-meter").start(record);
        Thread second = Thread.ofPlatform().name("west-meter").start(record);
        first.join();
        second.join();
        System.out.println("Plain: " + plain);
        System.out.println("Atomic: " + safe.get());
    }
}
