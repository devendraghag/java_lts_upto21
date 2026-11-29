package com.example.example.synchronization;

/**
 * Each receipt printer owns its mutable builder and never shares it with another thread.
 * Execution: Each named printer builds and prints its own receipt.
 * Interview point: No synchronization is needed for confined data. Returning that builder to a
 * shared cache would break confinement.
 * Expected output: eastDesk: paid | westDesk: paid (order may vary)
 */
public class Synchronization73ThreadConfinement {
    public static void main(String[] args) throws InterruptedException {
        Runnable print = () -> {
            StringBuilder receipt = new StringBuilder(Thread.currentThread().getName());
            receipt.append(": paid");
            System.out.println(receipt);
        };
        Thread first = Thread.ofPlatform().name("eastDesk").start(print);
        Thread second = Thread.ofPlatform().name("westDesk").start(print);
        first.join();
        second.join();
    }
}
