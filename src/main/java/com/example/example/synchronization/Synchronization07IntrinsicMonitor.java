package com.example.example.synchronization;

/**
 * Every object has a monitor. Thread.holdsLock checks ownership by the current thread.
 * Execution: Inspect ownership before, inside, and after entering the ticket gate.
 * Interview point: The JVM releases the monitor on block exit, including on exceptions; there is
 * no timed acquisition.
 * Expected output: Before: false | Inside: true | After: false
 */
public class Synchronization07IntrinsicMonitor {
    public static void main(String[] args) {
        Object ticketGate = new Object();
        System.out.println("Before: " + Thread.holdsLock(ticketGate));
        synchronized (ticketGate) {
            System.out.println("Inside: " + Thread.holdsLock(ticketGate));
        }
        System.out.println("After: " + Thread.holdsLock(ticketGate));
    }
}
