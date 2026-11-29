package com.example.example.synchronization;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * A barber sleeps on an empty waiting-room queue. Customers leave when all chairs are taken.
 * Execution: Seat Amy before opening; Ben finds the chair occupied. The barber takes Amy, then
 * waits for a closing message.
 * Interview point: BlockingQueue supplies safe handoff. Customers use offer to avoid waiting
 * outside a full shop.
 * Expected output: Ben seated: false | Haircut: Amy
 */
public class Synchronization79SleepingBarber {
    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<String> chairs = new ArrayBlockingQueue<>(1);
        chairs.add("Amy");
        System.out.println("Ben seated: " + chairs.offer("Ben"));
        Thread barber = Thread.ofPlatform().name("barber").start(() -> {
            try {
                while (true) {
                    String customer = chairs.take();
                    if (customer.equals("CLOSED")) {
                        return;
                    }
                    System.out.println("Haircut: " + customer);
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
        });
        chairs.put("CLOSED");
        barber.join();
    }
}
