package com.example.example.synchronization;

import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * A bulletin board lets readers share a read lock and makes a publisher acquire an exclusive write
 * lock.
 * Execution: Publish a notice under the write lock, start two readers, then publish and read the
 * immutable alternative.
 * Interview point: For a single immutable message an AtomicReference is a simpler alternative.
 * Locks can protect a group of related fields.
 * Expected output: Read: open | Read: open | Snapshot: open
 */
public class Synchronization77ReaderWriter {
    private static final ReadWriteLock gate = new ReentrantReadWriteLock();
    private static String notice = "closed";

    public static void main(String[] args) throws InterruptedException {
        gate.writeLock().lock();
        try {
            notice = "open";
        } finally {
            gate.writeLock().unlock();
        }
        Runnable read = () -> {
            gate.readLock().lock();
            try {
                System.out.println("Read: " + notice);
            } finally {
                gate.readLock().unlock();
            }
        };
        Thread first = Thread.ofPlatform().name("lobby").start(read);
        Thread second = Thread.ofPlatform().name("office").start(read);
        first.join();
        second.join();
        AtomicReference<String> snapshot = new AtomicReference<>("closed");
        snapshot.set("open");
        System.out.println("Snapshot: " + snapshot.get());
    }
}
