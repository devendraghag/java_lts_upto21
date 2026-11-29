package com.example.example.synchronization;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Manage the shipment status using AtomicReference. Each update affects a single atomic value.
 * Execution: Initialize the shipment status, inspect old and new values, then demonstrate
 * publication and comparison modes.
 * Interview point: CAS compares reference identity. Update functions may be retried and should be
 * side-effect free.
 * Expected output: Initial: NEW | Previous: NEW | Changed: true | ... | Final: NEW
 */
public class Synchronization42AtomicReference {
    public static void main(String[] args) {
        AtomicReference<String> status = new AtomicReference<>("NEW");
        status.set("NEW");
        System.out.println("Initial: " + status.get());
        System.out.println("Previous: " + status.getAndSet("READY"));
        System.out.println("Changed: " + status.compareAndSet("READY", "NEW"));
        System.out.println("Witness: " + status.compareAndExchange("NEW", "READY"));
        System.out.println("getAndUpdate: " + status.getAndUpdate(old -> old + "-A"));
        System.out.println("updateAndGet: " + status.updateAndGet(old -> old + "-B"));
        System.out.println("getAndAccumulate: " + status.getAndAccumulate("packed", (old, step) -> old + "/" + step));
        System.out.println("accumulateAndGet: " + status.accumulateAndGet("sent", (old, step) -> old + "/" + step));

        // Publish the value with release semantics and read it with acquire semantics.
        status.lazySet("READY");
        System.out.println("Published: " + status.getAcquire());

        // These modes illustrate access ordering on an isolated value. Plain access alone
        // does not safely publish data between threads. Weak CAS can fail spuriously.
        status.setPlain("NEW");
        status.setOpaque(status.getPlain());
        status.setRelease(status.getOpaque());
        status.compareAndExchangeAcquire("NEW", "READY");
        status.compareAndExchangeRelease("READY", "NEW");
        // Each attempt keeps the same value even if it succeeds.
        status.weakCompareAndSetPlain("NEW", "NEW");
        status.weakCompareAndSetAcquire("NEW", "NEW");
        status.weakCompareAndSetRelease("NEW", "NEW");
        status.weakCompareAndSetVolatile("NEW", "NEW");
        System.out.println("Final: " + status.get());
    }
}
