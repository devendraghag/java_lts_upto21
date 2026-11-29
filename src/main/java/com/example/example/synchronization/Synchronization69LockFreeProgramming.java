package com.example.example.synchronization;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * A ticket issuer retries CAS when another issuer advances the sequence first.
 * Execution: Read a sequence number, attempt the increment, and reread on failure. Join both
 * issuers.
 * Interview point: A failed strong CAS means someone else made progress. System-wide progress does
 * not bound one issuer's retries.
 * Expected output: Issued: 2
 */
public class Synchronization69LockFreeProgramming {
    private static final AtomicInteger sequence = new AtomicInteger();

    private static void issue() {
        int seen;
        do {
            seen = sequence.get();
        } while (!sequence.compareAndSet(seen, seen + 1));
    }

    public static void main(String[] args) throws InterruptedException {
        Thread first = Thread.ofPlatform().name("eastDesk").start(Synchronization69LockFreeProgramming::issue);
        Thread second = Thread.ofPlatform().name("westDesk").start(Synchronization69LockFreeProgramming::issue);
        first.join();
        second.join();
        System.out.println("Issued: " + sequence.get());
    }
}
