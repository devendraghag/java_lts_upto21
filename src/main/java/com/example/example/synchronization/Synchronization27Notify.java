package com.example.example.synchronization;

/**
 * notify wakes one arbitrary waiter on the parcel monitor.
 * Execution: Start the receiver, publish under the same lock, then wake one receiver. A late
 * arrival sees ready immediately.
 * Interview point: Suitable for one receiver; a single arbitrary wakeup with distinct predicates
 * can miss progress.
 * Expected output: receiver-1 received delivery
 */
public class Synchronization27Notify {
    private static final Object monitor = new Object();
    private static boolean ready;

    private static void receive() {
        try {
            synchronized (monitor) {
                while (!ready) {
                    monitor.wait();
                }
                System.out.println(Thread.currentThread().getName() + " received delivery");
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread first = Thread.ofPlatform().name("receiver-1").start(Synchronization27Notify::receive);
        synchronized (monitor) {
            ready = true;
            monitor.notify();
        }
        first.join();
    }
}
