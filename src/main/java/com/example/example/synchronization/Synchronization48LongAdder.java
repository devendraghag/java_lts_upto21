package com.example.example.synchronization;

import java.util.concurrent.atomic.LongAdder;

/**
 * Combine many meter updates into a total with a striped adder.
 * Execution: Record two readings, join the meter, collect the result, and begin a fresh interval.
 * Interview point: Scales under contention; retrieval is not an atomic snapshot during concurrent
 * updates. Reset only after writers finish.
 * Expected output: Reading: 8 | Collected: 8 | Next interval: 0
 */
public class Synchronization48LongAdder {
    public static void main(String[] args) throws InterruptedException {
        LongAdder total = new LongAdder();
        Thread eastMeter = Thread.ofPlatform().name("eastMeter").start(() -> {
            total.add(5);
        });
        total.add(3);
        eastMeter.join();
        total.increment();
        total.decrement();
        System.out.println("Reading: " + total.sum());
        System.out.println("Collected: " + total.sumThenReset());
        total.reset();
        System.out.println("Next interval: " + total.sum());
    }
}
