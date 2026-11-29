package com.example.example.synchronization;

/**
 * A static synchronized method protects the shared ticket sequence using the declaring class
 * monitor.
 * Execution: Start two named ticket desks, issue one ticket each, then join both before reading
 * the count.
 * Interview point: One sequence serves all desks; unrelated static synchronized methods on this
 * class also compete.
 * Expected output: Tickets: 2
 */
public class Synchronization02SynchronizedStaticMethod {
    private static class Desk {
        private static int tickets;

        private static synchronized void issue() {
            tickets++;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread first = Thread.ofPlatform().name("eastDesk").start(Desk::issue);
        Thread second = Thread.ofPlatform().name("westDesk").start(Desk::issue);
        first.join();
        second.join();
        System.out.println("Tickets: " + Desk.tickets);
    }
}
