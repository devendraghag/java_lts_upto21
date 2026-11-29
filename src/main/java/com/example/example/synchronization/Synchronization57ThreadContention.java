package com.example.example.synchronization;

/**
 * Many workers updating the same tally compete for shared coordination.
 * Execution: Two desks record ten items each, first individually and then in one batch per desk.
 * Interview point: Local batching reduces shared updates. This example counts acquisitions rather
 * than making timing claims.
 * Expected output: Per-item updates: 20 | Batched updates: 2 | Items per approach: 20, 20
 */
public class Synchronization57ThreadContention {
    private static class Tally {
        private int total;
        private int calls;

        private synchronized void add(int amount) {
            total += amount;
            calls++;
        }
    }

    private static final Tally single = new Tally();
    private static final Tally batched = new Tally();

    public static void main(String[] args) throws InterruptedException {
        Runnable count = () -> {
            int local = 0;
            for (int item = 0; item < 10; item++) {
                single.add(1);
                local++;
            }
            batched.add(local);
        };
        Thread first = Thread.ofPlatform().name("eastDesk").start(count);
        Thread second = Thread.ofPlatform().name("westDesk").start(count);
        first.join();
        second.join();
        System.out.println("Per-item updates: " + single.calls);
        System.out.println("Batched updates: " + batched.calls);
        System.out.println("Items per approach: " + single.total + ", " + batched.total);
    }
}
