package com.example.example.synchronization;

import java.util.concurrent.Semaphore;

/**
 * A parking lot issues one permit per available space.
 * Execution: Reserve both spaces, try admitting one more car, then return the original permits.
 * Interview point: Bounds concurrent users; a permit has no owner, so every successful acquire
 * needs exactly one release.
 * Expected output: Admitted another: false | Free spaces: 2
 */
public class Synchronization34Semaphore {
    public static void main(String[] args) throws InterruptedException {
        Semaphore spaces = new Semaphore(2);
        spaces.acquire(2);
        try {
            boolean admitted = spaces.tryAcquire();
            try {
                System.out.println("Admitted another: " + admitted);
            } finally {
                if (admitted) {
                    spaces.release();
                }
            }
        } finally {
            spaces.release(2);
        }
        System.out.println("Free spaces: " + spaces.availablePermits());
    }
}
