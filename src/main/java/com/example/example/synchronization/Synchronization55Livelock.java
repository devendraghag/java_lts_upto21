package com.example.example.synchronization;

/**
 * Two polite carts repeatedly switch to the same aisle and neither passes.
 * Execution: Simulate three simultaneous lane changes; assign the first cart the right of way.
 * Interview point: This bounded model fixes the sequence of choices; real retry schedules vary. A
 * tie-break rule guarantees progress here.
 * Expected output: Blocked rounds: 3 | Carts passed: 2
 */
public class Synchronization55Livelock {
    public static void main(String[] args) {
        int leftCartLane = 0;
        int rightCartLane = 0;
        int retries = 0;
        while (leftCartLane == rightCartLane && retries < 3) {
            leftCartLane = 1 - leftCartLane;
            rightCartLane = 1 - rightCartLane;
            retries++;
        }
        System.out.println("Blocked rounds: " + retries);
        rightCartLane = 1 - leftCartLane; // Only the lower-priority cart yields.
        System.out.println("Carts passed: " + (leftCartLane != rightCartLane ? 2 : 0));
    }
}
