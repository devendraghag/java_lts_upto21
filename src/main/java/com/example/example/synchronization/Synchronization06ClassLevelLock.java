package com.example.example.synchronization;

/**
 * Two distinct desk instances use one class monitor for a static ticket count.
 * Execution: Start two named ticket desks, issue one ticket each, then join both before reading
 * the count.
 * Interview point: One lock coordinates all instances; adding more desks cannot increase write
 * concurrency.
 * Expected output: Tickets: 2
 */
public class Synchronization06ClassLevelLock {
    private static class Desk {
        private static int tickets;

        private void issue() {
            synchronized (Desk.class) {
                tickets++;
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Desk east = new Desk();
        Desk west = new Desk();
        Thread first = Thread.ofPlatform().name("eastDesk").start(east::issue);
        Thread second = Thread.ofPlatform().name("westDesk").start(west::issue);
        first.join();
        second.join();
        System.out.println("Tickets: " + Desk.tickets);
    }
}
