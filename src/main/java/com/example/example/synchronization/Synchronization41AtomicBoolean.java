package com.example.example.synchronization;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Manage the checkout availability using AtomicBoolean. Each update affects a single atomic value.
 * Execution: Initialize the checkout availability, inspect old and new values, then demonstrate
 * publication and comparison modes.
 * Interview point: CAS can claim a flag in one step; several separate flag operations are not a
 * transaction.
 * Expected output: Initial: false | Previous: false | Changed: true | ... | Final: false
 */
public class Synchronization41AtomicBoolean {
    public static void main(String[] args) {
        AtomicBoolean open = new AtomicBoolean(false);
        open.set(false);
        System.out.println("Initial: " + open.get());
        System.out.println("Previous: " + open.getAndSet(true));
        System.out.println("Changed: " + open.compareAndSet(true, false));
        System.out.println("Witness: " + open.compareAndExchange(false, true));

        // Publish the value with release semantics and read it with acquire semantics.
        open.lazySet(true);
        System.out.println("Published: " + open.getAcquire());

        // These modes illustrate access ordering on an isolated value. Plain access alone
        // does not safely publish data between threads. Weak CAS can fail spuriously.
        open.setPlain(false);
        open.setOpaque(open.getPlain());
        open.setRelease(open.getOpaque());
        open.compareAndExchangeAcquire(false, true);
        open.compareAndExchangeRelease(true, false);
        // Each attempt keeps the same value even if it succeeds.
        open.weakCompareAndSetPlain(false, false);
        open.weakCompareAndSetAcquire(false, false);
        open.weakCompareAndSetRelease(false, false);
        open.weakCompareAndSetVolatile(false, false);
        System.out.println("Final: " + open.get());
    }
}
