package com.example.example.synchronization;

import java.util.concurrent.atomic.AtomicReferenceArray;

/**
 * Manage the per-desk status using AtomicReferenceArray. Each slot has its own atomic operations.
 * Execution: Initialize the per-desk status, inspect old and new values, then demonstrate
 * publication and comparison modes.
 * Interview point: CAS compares reference identity. Update functions may be retried and should be
 * side-effect free.
 * Expected output: Slots: 2 | Initial: NEW | Previous: NEW | Changed: true | ... | Final: NEW
 */
public class Synchronization45AtomicReferenceArray {
    public static void main(String[] args) {
        AtomicReferenceArray<String> status = new AtomicReferenceArray<>(2);
        System.out.println("Slots: " + status.length());
        status.set(0, "NEW");
        System.out.println("Initial: " + status.get(0));
        System.out.println("Previous: " + status.getAndSet(0, "READY"));
        System.out.println("Changed: " + status.compareAndSet(0, "READY", "NEW"));
        System.out.println("Witness: " + status.compareAndExchange(0, "NEW", "READY"));
        System.out.println("getAndUpdate: " + status.getAndUpdate(0, old -> old + "-A"));
        System.out.println("updateAndGet: " + status.updateAndGet(0, old -> old + "-B"));
        System.out.println("getAndAccumulate: " + status.getAndAccumulate(0, "packed", (old, step) -> old + "/" + step));
        System.out.println("accumulateAndGet: " + status.accumulateAndGet(0, "sent", (old, step) -> old + "/" + step));

        // Publish the value with release semantics and read it with acquire semantics.
        status.lazySet(0, "READY");
        System.out.println("Published: " + status.getAcquire(0));

        // These modes illustrate access ordering on an isolated value. Plain access alone
        // does not safely publish data between threads. Weak CAS can fail spuriously.
        status.setPlain(0, "NEW");
        status.setOpaque(0, status.getPlain(0));
        status.setRelease(0, status.getOpaque(0));
        status.compareAndExchangeAcquire(0, "NEW", "READY");
        status.compareAndExchangeRelease(0, "READY", "NEW");
        // Each attempt keeps the same value even if it succeeds.
        status.weakCompareAndSetPlain(0, "NEW", "NEW");
        status.weakCompareAndSetAcquire(0, "NEW", "NEW");
        status.weakCompareAndSetRelease(0, "NEW", "NEW");
        status.weakCompareAndSetVolatile(0, "NEW", "NEW");
        System.out.println("Final: " + status.get(0));
    }
}
