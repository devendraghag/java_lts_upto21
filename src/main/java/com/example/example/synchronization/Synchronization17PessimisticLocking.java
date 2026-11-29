package com.example.example.synchronization;

import java.util.concurrent.locks.ReentrantLock;

/**
 * A ticket office locks before checking the last available seat and making the reservation.
 * Execution: Two customers attempt a reservation. Only the first caller inside the lock finds a
 * seat.
 * Interview point: Check and update are indivisible; competing customers must wait for the lock.
 * Expected output: amy booked | ben sold out (either customer may win)
 */
public class Synchronization17PessimisticLocking {
    private static final ReentrantLock lock = new ReentrantLock();
    private static int seats = 1;

    private static void reserve() {
        lock.lock();
        try {
            String customer = Thread.currentThread().getName();
            if (seats > 0) {
                seats--;
                System.out.println(customer + " booked");
            } else {
                System.out.println(customer + " sold out");
            }
        } finally {
            lock.unlock();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread first = Thread.ofPlatform().name("amy").start(Synchronization17PessimisticLocking::reserve);
        Thread second = Thread.ofPlatform().name("ben").start(Synchronization17PessimisticLocking::reserve);
        first.join();
        second.join();
    }
}
