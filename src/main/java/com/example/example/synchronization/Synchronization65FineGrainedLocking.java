package com.example.example.synchronization;

/**
 * Each warehouse shelf owns a monitor so unrelated deliveries can proceed independently.
 * Execution: Assign each named worker a separate shelf and sum their counts after join.
 * Interview point: Improves concurrency; an operation spanning shelves needs additional
 * coordination.
 * Expected output: Stock: 2
 */
public class Synchronization65FineGrainedLocking {
    private static class Shelf {
        private int units;

        private synchronized void deliver() {
            units++;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Shelf top = new Shelf();
        Shelf bottom = new Shelf();
        Thread first = Thread.ofPlatform().name("top-shelf").start(top::deliver);
        Thread second = Thread.ofPlatform().name("bottom-shelf").start(bottom::deliver);
        first.join();
        second.join();
        System.out.println("Stock: " + (top.units + bottom.units));
    }
}
