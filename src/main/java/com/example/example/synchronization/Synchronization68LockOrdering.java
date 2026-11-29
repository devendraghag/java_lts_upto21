package com.example.example.synchronization;

/**
 * Bank transfers acquire two account monitors in ascending immutable account ID order.
 * Execution: Start opposite one-unit transfers, lock accounts in the same order in both, then
 * check balances.
 * Interview point: A consistent order prevents circular wait. IDs must be unique and every
 * transfer must respect the order.
 * Expected output: Balances: 10, 10
 */
public class Synchronization68LockOrdering {
    private static class Account {
        private final int id;
        private int balance = 10;

        private Account(int id) {
            this.id = id;
        }
    }

    private static void transfer(Account from, Account to) {
        Account first = from.id < to.id ? from : to;
        Account second = first == from ? to : from;
        synchronized (first) {
            synchronized (second) {
                from.balance--;
                to.balance++;
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Account a = new Account(1);
        Account b = new Account(2);
        Thread outgoing = Thread.ofPlatform().name("outgoing").start(() -> transfer(a, b));
        Thread incoming = Thread.ofPlatform().name("incoming").start(() -> transfer(b, a));
        outgoing.join();
        incoming.join();
        System.out.println("Balances: " + a.balance + ", " + b.balance);
    }
}
