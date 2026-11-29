package com.example.example.synchronization;

import java.util.concurrent.Semaphore;

/**
 * Three diners each need the two forks beside their seat before eating.
 * Execution: Each diner takes a permit, locks adjacent forks, eats once, then releases forks and
 * permit. Join all diners.
 * Interview point: Limiting admission to two prevents a three-way circular wait. Global fork
 * ordering is another solution.
 * Expected output: diner-0 ate | diner-1 ate | diner-2 ate (order may vary)
 */
public class Synchronization78DiningPhilosophers {
    private static final Semaphore table = new Semaphore(2);
    private static final Object[] forks = {new Object(), new Object(), new Object()};

    private static void dine(int seat) {
        try {
            table.acquire();
            try {
                synchronized (forks[seat]) {
                    synchronized (forks[(seat + 1) % forks.length]) {
                        System.out.println(Thread.currentThread().getName() + " ate");
                    }
                }
            } finally {
                table.release();
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread[] diners = new Thread[forks.length];
        for (int seat = 0; seat < diners.length; seat++) {
            int index = seat;
            diners[seat] = Thread.ofPlatform().name("diner-" + seat).start(() -> dine(index));
        }
        for (Thread diner : diners) {
            diner.join();
        }
    }
}
