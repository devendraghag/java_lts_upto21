package com.example.example.synchronization;

/**
 * A desk can enter another synchronized method on the same receiver while issuing a ticket.
 * Execution: Start two named ticket desks, issue one ticket each, then join both before reading
 * the count.
 * Interview point: Nested calls compose safely; reentrancy cannot prevent cycles involving two
 * different locks.
 * Expected output: Tickets: 2
 */
public class Synchronization08ReentrantSynchronization {
    private static class Desk {
        private int tickets;

        private synchronized void recordTicket() {
            tickets++;
        }

        private synchronized void issue() {
            recordTicket();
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
