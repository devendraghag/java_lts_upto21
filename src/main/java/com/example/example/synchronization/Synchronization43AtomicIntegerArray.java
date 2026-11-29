package com.example.example.synchronization;

import java.util.concurrent.atomic.AtomicIntegerArray;

/**
 * Manage the per-bin stock using AtomicIntegerArray. Each slot has its own atomic operations.
 * Execution: Initialize the per-bin stock, inspect old and new values, then demonstrate
 * publication and comparison modes.
 * Interview point: Atomic arithmetic avoids lost updates; several separate calls do not form one
 * transaction.
 * Expected output: Slots: 2 | Initial: 0 | Previous: 0 | Changed: true | ... | Final: 0
 */
public class Synchronization43AtomicIntegerArray {
    public static void main(String[] args) {
        AtomicIntegerArray count = new AtomicIntegerArray(2);
        System.out.println("Slots: " + count.length());
        count.set(0, 0);
        System.out.println("Initial: " + count.get(0));
        System.out.println("Previous: " + count.getAndSet(0, 1));
        System.out.println("Changed: " + count.compareAndSet(0, 1, 0));
        System.out.println("Witness: " + count.compareAndExchange(0, 0, 1));
        System.out.println("getAndIncrement: " + count.getAndIncrement(0));
        System.out.println("incrementAndGet: " + count.incrementAndGet(0));
        System.out.println("getAndDecrement: " + count.getAndDecrement(0));
        System.out.println("decrementAndGet: " + count.decrementAndGet(0));
        System.out.println("getAndAdd: " + count.getAndAdd(0, 4));
        System.out.println("addAndGet: " + count.addAndGet(0, 2));
        System.out.println("getAndUpdate: " + count.getAndUpdate(0, old -> old * 2));
        System.out.println("updateAndGet: " + count.updateAndGet(0, old -> old + 1));
        System.out.println("getAndAccumulate: " + count.getAndAccumulate(0, 5, Math::max));
        System.out.println("accumulateAndGet: " + count.accumulateAndGet(0, 3, Math::min));

        // Publish the value with release semantics and read it with acquire semantics.
        count.lazySet(0, 1);
        System.out.println("Published: " + count.getAcquire(0));

        // These modes illustrate access ordering on an isolated value. Plain access alone
        // does not safely publish data between threads. Weak CAS can fail spuriously.
        count.setPlain(0, 0);
        count.setOpaque(0, count.getPlain(0));
        count.setRelease(0, count.getOpaque(0));
        count.compareAndExchangeAcquire(0, 0, 1);
        count.compareAndExchangeRelease(0, 1, 0);
        // Each attempt keeps the same value even if it succeeds.
        count.weakCompareAndSetPlain(0, 0, 0);
        count.weakCompareAndSetAcquire(0, 0, 0);
        count.weakCompareAndSetRelease(0, 0, 0);
        count.weakCompareAndSetVolatile(0, 0, 0);
        System.out.println("Final: " + count.get(0));
    }
}
