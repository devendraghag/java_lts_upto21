package com.example.example.synchronization;

import java.util.concurrent.Exchanger;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * An Exchanger pairs two warehouse workers and swaps their parcels.
 * Execution: Send a label from the packing thread and exchange a receipt from main.
 * Interview point: A two-way handoff needs a partner; timed exchange avoids waiting indefinitely.
 * Expected output: Packing received: receipt | Desk received: label (order may vary)
 */
public class Synchronization38Exchanger {
    public static void main(String[] args) throws InterruptedException, TimeoutException {
        Exchanger<String> desk = new Exchanger<>();
        Thread packing = Thread.ofPlatform().name("packing").start(() -> {
            try {
                System.out.println("Packing received: " + desk.exchange("label", 3, TimeUnit.SECONDS));
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } catch (TimeoutException timeout) {
                throw new IllegalStateException(timeout);
            }
        });
        System.out.println("Desk received: " + desk.exchange("receipt", 3, TimeUnit.SECONDS));
        packing.join();
    }
}
