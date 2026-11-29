package com.example.example.synchronization;

/**
 * A private final monitor protects just the ticket update inside an instance method.
 * Execution: Start two named ticket desks, issue one ticket each, then join both before reading
 * the count.
 * Interview point: Work outside the block can overlap; all writers must use the same monitor.
 * Expected output: Tickets: 2
 */
public class Synchronization03SynchronizedInstanceBlock {
    private static class Desk {
        private int tickets;
        private final Object gate = new Object();

        private void issue() {
            synchronized (gate) {
                tickets++;
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Desk east = new Desk();
        Thread first = Thread.ofPlatform().name("eastDesk").start(east::issue);
        Thread second = Thread.ofPlatform().name("westDesk").start(east::issue);
        first.join();
        second.join();
        System.out.println("Tickets: " + east.tickets);
    }
}
