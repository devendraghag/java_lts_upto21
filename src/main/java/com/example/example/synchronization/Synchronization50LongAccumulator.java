package com.example.example.synchronization;

import java.util.concurrent.atomic.LongAccumulator;

/**
 * Track peak meter readings using an associative maximum and a zero identity for nonnegative
 * readings.
 * Execution: Record two readings, join the meter, collect the result, and begin a fresh interval.
 * Interview point: Scales under contention; retrieval is not an atomic snapshot during concurrent
 * updates. Reset only after writers finish.
 * Expected output: Reading: 5 | Collected: 5 | Next interval: 0
 */
public class Synchronization50LongAccumulator {
    public static void main(String[] args) throws InterruptedException {
        LongAccumulator peak = new LongAccumulator(Math::max, 0);
        Thread eastMeter = Thread.ofPlatform().name("eastMeter").start(() -> {
            peak.accumulate(5);
        });
        peak.accumulate(3);
        eastMeter.join();
        System.out.println("Reading: " + peak.get());
        System.out.println("Collected: " + peak.getThenReset());
        peak.reset();
        System.out.println("Next interval: " + peak.get());
    }
}
