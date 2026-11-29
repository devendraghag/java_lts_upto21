package com.example.example.synchronization;

import java.util.concurrent.atomic.DoubleAccumulator;

/**
 * Track peak meter readings using an associative maximum and a zero identity for nonnegative
 * readings.
 * Execution: Record two readings, join the meter, collect the result, and begin a fresh interval.
 * Interview point: Scales under contention; retrieval is not an atomic snapshot during concurrent
 * updates. Reset only after writers finish.
 * Expected output: Reading: 2.5 | Collected: 2.5 | Next interval: 0.0
 */
public class Synchronization51DoubleAccumulator {
    public static void main(String[] args) throws InterruptedException {
        DoubleAccumulator peak = new DoubleAccumulator(Math::max, 0);
        Thread eastMeter = Thread.ofPlatform().name("eastMeter").start(() -> {
            peak.accumulate(2.5);
        });
        peak.accumulate(1.5);
        eastMeter.join();
        System.out.println("Reading: " + peak.get());
        System.out.println("Collected: " + peak.getThenReset());
        peak.reset();
        System.out.println("Next interval: " + peak.get());
    }
}
