package com.example.example.synchronization;

/**
 * A static block of synchronized code can guard a shared sequence with the class literal.
 * Execution: Start two named ticket desks, issue one ticket each, then join both before reading
 * the count.
 * Interview point: Only this section is serialized; other code can also acquire the publicly
 * accessible class monitor.
 * Expected output: Tickets: 2
 */
public class Synchronization04SynchronizedStaticBlock {
    private static class Desk {
        private static int tickets;

        private static void issue() {
            synchronized (Desk.class) {
                tickets++;
            }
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
