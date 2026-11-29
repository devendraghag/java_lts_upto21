package com.example.example.synchronization;

/**
 * One warehouse monitor protects both shelf counts as one unit.
 * Execution: Each delivery enters one synchronized method; join before reading the final
 * inventory.
 * Interview point: Easy to maintain cross-shelf invariants, but independent shelf deliveries still
 * serialize.
 * Expected output: Stock: 2
 */
public class Synchronization64CoarseGrainedLocking {
    private static int top;
    private static int bottom;

    private static synchronized void deliver() {
        if (top == 0) {
            top++;
        } else {
            bottom++;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread first = Thread.ofPlatform().name("eastDesk").start(Synchronization64CoarseGrainedLocking::deliver);
        Thread second = Thread.ofPlatform().name("westDesk").start(Synchronization64CoarseGrainedLocking::deliver);
        first.join();
        second.join();
        System.out.println("Stock: " + (top + bottom));
    }
}
