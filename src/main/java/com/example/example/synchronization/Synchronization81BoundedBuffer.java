package com.example.example.synchronization;

import java.util.ArrayDeque;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * A finite dispatch buffer blocks a producer when full and a consumer when empty.
 * Execution: Produce three jobs for a two-slot FIFO. Each put signals an item; each take signals
 * space. Finish after three removals.
 * Interview point: Two Conditions target opposite wait sets and avoid waking unrelated callers.
 * ArrayBlockingQueue packages this behavior.
 * Expected output: Job 1 | Job 2 | Job 3
 */
public class Synchronization81BoundedBuffer {
    private static class Buffer {
        private final ArrayDeque<Integer> jobs = new ArrayDeque<>();
        private final ReentrantLock gate = new ReentrantLock();
        private final Condition hasSpace = gate.newCondition();
        private final Condition hasItem = gate.newCondition();

        private void put(int job) throws InterruptedException {
            gate.lock();
            try {
                while (jobs.size() == 2) {
                    hasSpace.await();
                }
                jobs.addLast(job);
                hasItem.signal();
            } finally {
                gate.unlock();
            }
        }

        private int take() throws InterruptedException {
            gate.lock();
            try {
                while (jobs.isEmpty()) {
                    hasItem.await();
                }
                int job = jobs.removeFirst();
                hasSpace.signal();
                return job;
            } finally {
                gate.unlock();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Buffer buffer = new Buffer();
        Thread dispatcher = Thread.ofPlatform().name("dispatcher").start(() -> {
            try {
                for (int i = 0; i < 3; i++) {
                    System.out.println("Job " + buffer.take());
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
        });
        for (int job = 1; job <= 3; job++) {
            buffer.put(job);
        }
        dispatcher.join();
    }
}
