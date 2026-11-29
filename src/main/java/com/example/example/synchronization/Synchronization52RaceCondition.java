package com.example.example.synchronization;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Two customers can each pass a balance check before either withdrawal is recorded.
 * Execution: Stage two stale checks against one ticket, then repeat using compareAndSet. The
 * staged interleaving is deterministic.
 * Interview point: Even individually atomic reads and writes cannot protect a multi-step decision.
 * CAS combines the check and update.
 * Expected output: Unsafe bookings: 2 | CAS bookings: 1
 */
public class Synchronization52RaceCondition {
    public static void main(String[] args) {
        AtomicInteger seats = new AtomicInteger(1);
        boolean amySawSeat = seats.get() == 1;
        boolean benSawSeat = seats.get() == 1;
        int bookings = 0;
        if (amySawSeat) {
            seats.set(0);
            bookings++;
        }
        if (benSawSeat) {
            seats.set(0);
            bookings++;
        }
        System.out.println("Unsafe bookings: " + bookings);
        seats.set(1);
        bookings = seats.compareAndSet(1, 0) ? 1 : 0;
        if (seats.compareAndSet(1, 0)) {
            bookings++;
        }
        System.out.println("CAS bookings: " + bookings);
    }
}
