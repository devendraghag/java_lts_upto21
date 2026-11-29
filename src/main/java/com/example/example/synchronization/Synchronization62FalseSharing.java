package com.example.example.synchronization;

import java.util.concurrent.atomic.AtomicLongArray;

/**
 * Independent writers to adjacent meter counters may invalidate the same CPU cache line.
 * Execution: Run independent writers on adjacent slots, then repeat with slots sixteen longs
 * apart.
 * Interview point: Spacing slots can reduce cache traffic but costs memory. JVM layout and
 * hardware vary; this verifies totals, not speed.
 * Expected output: Adjacent total: 2000 | Spaced total: 2000
 */
public class Synchronization62FalseSharing {
    private static long record(int stride) throws InterruptedException {
        AtomicLongArray slots = new AtomicLongArray(stride + 1);
        Thread eastMeter = Thread.ofPlatform().name("eastMeter").start(() -> {
            for (int i = 0; i < 1000; i++) {
                slots.incrementAndGet(0);
            }
        });
        for (int i = 0; i < 1000; i++) {
            slots.incrementAndGet(stride);
        }
        eastMeter.join();
        return slots.get(0) + slots.get(stride);
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Adjacent total: " + record(1));
        System.out.println("Spaced total: " + record(16));
    }
}
