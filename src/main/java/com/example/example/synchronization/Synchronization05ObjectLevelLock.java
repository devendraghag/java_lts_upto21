package com.example.example.synchronization;

/**
 * Each ticket desk has its own monitor and its own counter.
 * Execution: Start two named ticket desks, issue one ticket each, then join both before reading
 * the count.
 * Interview point: Separate desks can progress independently; this cannot protect a counter shared
 * between desks.
 * Expected output: East: 1, West: 1
 */
public class Synchronization05ObjectLevelLock {
    private static class Desk {
        private int tickets;

        private synchronized void issue() {
            tickets++;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Desk east = new Desk();
        Desk west = new Desk();
        Thread first = Thread.ofPlatform().name("eastDesk").start(east::issue);
        Thread second = Thread.ofPlatform().name("westDesk").start(west::issue);
        first.join();
        second.join();
        System.out.println("East: " + east.tickets + ", West: " + west.tickets);
    }
}
