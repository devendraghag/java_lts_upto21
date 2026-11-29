package com.example.example.synchronization;

/**
 * Map warehouse bins onto a small fixed group of monitors using the bin number.
 * Execution: Two pickers update different bins. A bin always selects the same stripe.
 * Interview point: Fewer locks save memory; bins that map to the same stripe still contend.
 * Expected output: Bin 0: 1 | Bin 3: 1
 */
public class Synchronization66LockStriping {
    private static final Object[] stripes = {new Object(), new Object()};
    private static final int[] bins = new int[4];

    private static void add(int bin) {
        synchronized (stripes[bin % stripes.length]) {
            bins[bin]++;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread east = Thread.ofPlatform().name("east-picker").start(() -> add(0));
        Thread west = Thread.ofPlatform().name("west-picker").start(() -> add(3));
        east.join();
        west.join();
        System.out.println("Bin 0: " + bins[0]);
        System.out.println("Bin 3: " + bins[3]);
    }
}
