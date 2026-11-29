package com.example.example.synchronization;

import java.util.concurrent.CountDownLatch;

/**
 * A launch controller waits for two independent safety checks.
 * Execution: Each named inspector counts down; await returns after both checks complete.
 * Interview point: A latch is simple and one-shot; a missing countDown can leave the controller
 * waiting.
 * Expected output: Ready to launch
 */
public class Synchronization35CountDownLatch {
    public static void main(String[] args) throws InterruptedException {
        CountDownLatch checks = new CountDownLatch(2);
        Thread.ofPlatform().name("fuel-check").start(checks::countDown);
        Thread.ofPlatform().name("door-check").start(checks::countDown);
        checks.await();
        System.out.println("Ready to launch");
    }
}
