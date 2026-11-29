package com.example.example.synchronization;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * A packing desk hands a parcel to a courier through a one-slot channel.
 * Execution: Run the handoff once with wait/notifyAll and once with put/take. Both consumers can
 * start before the producers.
 * Interview point: A guarded monitor exposes the protocol; BlockingQueue supplies capacity and
 * waiting behavior in the library.
 * Expected output: Monitor: parcel | Queue: parcel
 */
public class Synchronization76ProducerConsumer {
    private static class Mailbox {
        private String parcel;

        private synchronized void put(String item) throws InterruptedException {
            while (parcel != null) {
                wait();
            }
            parcel = item;
            notifyAll();
        }

        private synchronized String take() throws InterruptedException {
            while (parcel == null) {
                wait();
            }
            String item = parcel;
            parcel = null;
            notifyAll();
            return item;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Mailbox mailbox = new Mailbox();
        Thread courier = Thread.ofPlatform().name("courier").start(() -> {
            try {
                System.out.println("Monitor: " + mailbox.take());
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
        });
        mailbox.put("parcel");
        courier.join();

        BlockingQueue<String> queue = new ArrayBlockingQueue<>(1);
        Thread expressCourier = Thread.ofPlatform().name("expressCourier").start(() -> {
            try {
                System.out.println("Queue: " + queue.take());
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
        });
        queue.put("parcel");
        expressCourier.join();
    }
}
