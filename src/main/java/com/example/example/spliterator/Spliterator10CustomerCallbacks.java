package com.example.example.spliterator;
// JDK history: Spliterator was introduced in JDK 8.

import java.util.List;
import java.util.Spliterator;

/**
 * Level 10: Divide a customer callback list between two support agents.
 */
public class Spliterator10CustomerCallbacks {
    record Customer(String name, String issue) {}

    public static void main(String[] args) {
        List<Customer> callbacks = List.of(
                new Customer("Diya", "Delivery date"),
                new Customer("Omar", "Missing invoice"),
                new Customer("Neha", "Return pickup"),
                new Customer("Arun", "Address change"));
        Spliterator<Customer> benWork = callbacks.spliterator();

        // The returned spliterator owns the first part of this ordered list.
        Spliterator<Customer> mayaWork = benWork.trySplit();
        if (mayaWork != null) {
            printAssignments("Maya", mayaWork);
        }

        // If the split failed, Ben still has the entire list.
        printAssignments("Ben", benWork);
    }

    static void printAssignments(String agent, Spliterator<Customer> customers) {
        customers.forEachRemaining(customer ->
                System.out.println(agent + " calls " + customer.name() + " about " + customer.issue()));
    }
}
