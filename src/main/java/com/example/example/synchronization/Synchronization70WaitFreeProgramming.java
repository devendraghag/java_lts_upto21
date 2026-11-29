package com.example.example.synchronization;

/**
 * A single publisher writes an immutable status snapshot; each reader completes in one volatile
 * read.
 * Execution: Publish a new status and read it without a loop, lock, or retry. This works for
 * replacement rather than increment.
 * Interview point: The operation takes bounded algorithmic steps of its own, independent of other
 * threads. Scheduling time is unbounded.
 * Expected output: Status: OPEN
 */
public class Synchronization70WaitFreeProgramming {
    private static volatile String status = "CLOSED";

    private static String readStatus() {
        return status;
    }

    public static void main(String[] args) throws InterruptedException {
        Thread publisher = Thread.ofPlatform().name("publisher").start(() -> status = "OPEN");
        publisher.join(); // Only orders this demonstration. The query itself never waits.
        System.out.println("Status: " + readStatus());
    }
}
