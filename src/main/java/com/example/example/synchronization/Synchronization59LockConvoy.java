package com.example.example.synchronization;

/**
 * A slow job at the front of a serialized printer queue delays every following job.
 * Execution: Sum service times before the last job; recompute with only the one-unit print step
 * inside the lock.
 * Interview point: A deterministic service-time model omits OS scheduling. Move independent
 * preparation outside the lock to reduce queueing.
 * Expected output: Last job waits: 11 ticks | After preparation outside: 2 ticks
 */
public class Synchronization59LockConvoy {
    private static int waitForLast(int[] serviceTimes) {
        int wait = 0;
        for (int i = 0; i < serviceTimes.length - 1; i++) {
            wait += serviceTimes[i];
        }
        return wait;
    }

    public static void main(String[] args) {
        int[] preparedUnderLock = {10, 1, 1};
        int[] printOnly = {1, 1, 1};
        System.out.println("Last job waits: " + waitForLast(preparedUnderLock) + " ticks");
        System.out.println("After preparation outside: " + waitForLast(printOnly) + " ticks");
    }
}
