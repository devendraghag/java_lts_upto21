package com.example.example.synchronization;

/**
 * wait releases the owned monitor while a receiver waits for a parcel.
 * Execution: Start the receiver, publish under the same lock, then wake one receiver. A late
 * arrival sees ready immediately.
 * Interview point: The receiver reacquires the monitor before returning; always retest the
 * predicate.
 * Expected output: receiver-1 received delivery
 */
public class Synchronization26Wait {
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
        Thread first = Thread.ofPlatform().name("receiver-1").start(Synchronization26Wait::receive);
        synchronized (monitor) {
            ready = true;
            monitor.notify();
        }
        first.join();
    }
}
