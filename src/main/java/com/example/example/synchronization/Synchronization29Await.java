package com.example.example.synchronization;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * await releases the dispatch lock while the receiver waits.
 * Execution: Start the receiver, publish under the same lock, then wake one receiver. A late
 * arrival sees ready immediately.
 * Interview point: It reacquires the lock before returning; a wait can end by interruption or a
 * spurious wakeup.
 * Expected output: receiver-1 received delivery
 */
public class Synchronization29Await {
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
        Thread first = Thread.ofPlatform().name("receiver-1").start(Synchronization29Await::receive);
        gate.lock();
        try {
            ready = true;
            available.signal();
        } finally {
            gate.unlock();
        }
        first.join();
    }
}
