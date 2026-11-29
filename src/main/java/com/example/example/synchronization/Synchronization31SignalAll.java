package com.example.example.synchronization;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * signalAll wakes every receiver waiting for a shared announcement.
 * Execution: Start the receivers, publish under the same lock, then wake all receivers. A late
 * arrival sees ready immediately.
 * Interview point: Useful when several receivers can proceed; waking many threads incurs extra
 * lock competition.
 * Expected output: receiver-1 received delivery | receiver-2 received delivery (order may vary)
 */
public class Synchronization31SignalAll {
    private static final ReentrantLock gate = new ReentrantLock();
    private static final Condition available = gate.newCondition();
    private static boolean ready;

    private static void receive() {
        try {
            gate.lock();
            try {
                while (!ready) {
                    available.await();
                }
                System.out.println(Thread.currentThread().getName() + " received delivery");
            } finally {
                gate.unlock();
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread first = Thread.ofPlatform().name("receiver-1").start(Synchronization31SignalAll::receive);
        Thread second = Thread.ofPlatform().name("receiver-2").start(Synchronization31SignalAll::receive);
        gate.lock();
        try {
            ready = true;
            available.signalAll();
        } finally {
            gate.unlock();
        }
        first.join();
        second.join();
    }
}
