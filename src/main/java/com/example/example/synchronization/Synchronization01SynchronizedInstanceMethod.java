package com.example.example.synchronization;

/**
 * An instance method can guard a shared ticket counter using its receiver's monitor.
 * Execution: Start two named ticket desks, issue one ticket each, then join both before reading
 * the count.
 * Interview point: Simple to audit, but callers on the same receiver serialize for the whole
 * method.
 * Expected output: Tickets: 2
 */
public class Synchronization01SynchronizedInstanceMethod {
    private static class Desk {
        private int tickets;

        private synchronized void issue() {
            tickets++;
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
