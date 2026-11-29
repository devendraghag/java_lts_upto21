package com.example.example.synchronization;

/**
 * A high-priority alarm waits on a low-priority lock owner while medium-priority work runs.
 * Execution: Model four medium-priority ticks ahead of the owner; then temporarily boost the owner
 * until release.
 * Interview point: This single-CPU scheduling model illustrates priority inheritance. Java
 * ReentrantLock does not promise priority inheritance.
 * Expected output: Alarm waits: 5 ticks | With inherited priority: 1 ticks
 */
public class Synchronization60PriorityInversion {
    public static void main(String[] args) {
        int ownerTicksToUnlock = 1;
        int mediumPriorityTicks = 4;
        int normalWait = mediumPriorityTicks + ownerTicksToUnlock;
        int boostedWait = ownerTicksToUnlock;
        System.out.println("Alarm waits: " + normalWait + " ticks");
        System.out.println("With inherited priority: " + boostedWait + " ticks");
    }
}
