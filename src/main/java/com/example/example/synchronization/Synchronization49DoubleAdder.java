package com.example.example.synchronization;

import java.util.concurrent.atomic.DoubleAdder;

/**
 * Combine many meter updates into a total with a striped adder.
 * Execution: Record two readings, join the meter, collect the result, and begin a fresh interval.
 * Interview point: Scales under contention; retrieval is not an atomic snapshot during concurrent
 * updates. Reset only after writers finish.
 * Expected output: Reading: 4.0 | Collected: 4.0 | Next interval: 0.0
 */
public class Synchronization49DoubleAdder {
    public static void main(String[] args) throws InterruptedException {
        DoubleAdder total = new DoubleAdder();
        Thread eastMeter = Thread.ofPlatform().name("eastMeter").start(() -> {
            total.add(2.5);
        });
        total.add(1.5);
        eastMeter.join();
        System.out.println("Reading: " + total.sum());
        System.out.println("Collected: " + total.sumThenReset());
        total.reset();
        System.out.println("Next interval: " + total.sum());
    }
}
