package com.example.example.synchronization;

/**
 * A published price snapshot can be read concurrently because its state never changes.
 * Execution: Construct one record containing immutable values and give both readers the same
 * snapshot.
 * Interview point: Immutable values simplify sharing. Mutable record components would still need
 * defensive copies.
 * Expected output: Tea: 20 | Tea: 20
 */
public class Synchronization74Immutability {
    private record Price(String item, int amount) {}

    public static void main(String[] args) throws InterruptedException {
        Price tea = new Price("Tea", 20);
        Runnable read = () -> System.out.println(tea.item() + ": " + tea.amount());
        Thread first = Thread.ofPlatform().name("cafe").start(read);
        Thread second = Thread.ofPlatform().name("kiosk").start(read);
        first.join();
        second.join();
    }
}
