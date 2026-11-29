package com.example.example.synchronization;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manage the daily order count using AtomicInteger. Each update affects a single atomic value.
 * Execution: Initialize the daily order count, inspect old and new values, then demonstrate
 * publication and comparison modes.
 * Interview point: Atomic arithmetic avoids lost updates; several separate calls do not form one
 * transaction.
 * Expected output: Initial: 0 | Previous: 0 | Changed: true | ... | Final: 0
 */
public class Synchronization39AtomicInteger {
    public static void main(String[] args) {
        AtomicInteger count = new AtomicInteger(0);
        count.set(0);
        System.out.println("Initial: " + count.get());
        System.out.println("Previous: " + count.getAndSet(1));
        System.out.println("Changed: " + count.compareAndSet(1, 0));
        System.out.println("Witness: " + count.compareAndExchange(0, 1));
        System.out.println("getAndIncrement: " + count.getAndIncrement());
        System.out.println("incrementAndGet: " + count.incrementAndGet());
        System.out.println("getAndDecrement: " + count.getAndDecrement());
        System.out.println("decrementAndGet: " + count.decrementAndGet());
        System.out.println("getAndAdd: " + count.getAndAdd(4));
        System.out.println("addAndGet: " + count.addAndGet(2));
        System.out.println("getAndUpdate: " + count.getAndUpdate(old -> old * 2));
        System.out.println("updateAndGet: " + count.updateAndGet(old -> old + 1));
        System.out.println("getAndAccumulate: " + count.getAndAccumulate(5, Math::max));
        System.out.println("accumulateAndGet: " + count.accumulateAndGet(3, Math::min));

        // Publish the value with release semantics and read it with acquire semantics.
        count.lazySet(1);
        System.out.println("Published: " + count.getAcquire());

        // These modes illustrate access ordering on an isolated value. Plain access alone
        // does not safely publish data between threads. Weak CAS can fail spuriously.
        count.setPlain(0);
        count.setOpaque(count.getPlain());
        count.setRelease(count.getOpaque());
        count.compareAndExchangeAcquire(0, 1);
        count.compareAndExchangeRelease(1, 0);
        // Each attempt keeps the same value even if it succeeds.
        count.weakCompareAndSetPlain(0, 0);
        count.weakCompareAndSetAcquire(0, 0);
        count.weakCompareAndSetRelease(0, 0);
        count.weakCompareAndSetVolatile(0, 0);
        System.out.println("Final: " + count.get());
    }
}
