package com.example.example.synchronization;

import java.util.concurrent.Phaser;

/**
 * A project team coordinates phases and can deregister when its work is finished.
 * Execution: Register two parties; the reviewer finishes phase zero and leaves, allowing the
 * coordinator to advance.
 * Interview point: Supports changing team size; forgetting to arrive prevents phase advancement.
 * Expected output: Review complete at phase 1
 */
public class Synchronization37Phaser {
    public static void main(String[] args) throws InterruptedException {
        Phaser review = new Phaser(2);
        Thread reviewer = Thread.ofPlatform().name("reviewer").start(review::arriveAndDeregister);
        int next = review.arriveAndAwaitAdvance();
        System.out.println("Review complete at phase " + next);
        review.arriveAndDeregister();
        reviewer.join();
    }
}
