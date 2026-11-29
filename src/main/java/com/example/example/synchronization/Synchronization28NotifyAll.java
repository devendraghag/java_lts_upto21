package com.example.example.synchronization;

/**
 * notifyAll wakes every observer of a delivery announcement.
 * Execution: Start the receivers, publish under the same lock, then wake all receivers. A late
 * arrival sees ready immediately.
 * Interview point: All observers compete to reacquire the monitor and check the condition.
 * Expected output: receiver-1 received delivery | receiver-2 received delivery (order may vary)
 */
public class Synchronization28NotifyAll {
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
        Thread first = Thread.ofPlatform().name("receiver-1").start(Synchronization28NotifyAll::receive);
        Thread second = Thread.ofPlatform().name("receiver-2").start(Synchronization28NotifyAll::receive);
        synchronized (monitor) {
            ready = true;
            monitor.notifyAll();
        }
        first.join();
        second.join();
    }
}
