package com.example.example.synchronization;

/**
 * Split the service desk lock by responsibility: incoming tickets and completed tickets.
 * Execution: Record an arrival and a completion under different monitors; read after joining.
 * Interview point: Independent fields can change concurrently; reading both as one consistent
 * snapshot needs coordination.
 * Expected output: Arrived: 1 | Completed: 1
 */
public class Synchronization67LockSplitting {
    private static final Object intakeLock = new Object();
    private static final Object completionLock = new Object();
    private static int arrived;
    private static int completed;

    public static void main(String[] args) throws InterruptedException {
        Thread reception = Thread.ofPlatform().name("reception").start(() -> {
            synchronized (intakeLock) {
                arrived++;
            }
        });
        Thread dispatch = Thread.ofPlatform().name("dispatch").start(() -> {
            synchronized (completionLock) {
                completed++;
            }
        });
        reception.join();
        dispatch.join();
        System.out.println("Arrived: " + arrived);
        System.out.println("Completed: " + completed);
    }
}
