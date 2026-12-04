package com.example.example.spliterator;
// JDK history: Spliterator was introduced in JDK 8.

import java.util.List;
import java.util.Spliterator;

/**
 * Level 9: Review the first new hire, then hand the remaining hires to HR.
 */
public class Spliterator09EmployeeOnboarding {
    record Employee(String name, String department) {}

    public static void main(String[] args) {
        List<Employee> newHires = List.of(
                new Employee("Asha", "Engineering"),
                new Employee("Ravi", "Sales"),
                new Employee("Meera", "Finance"));
        Spliterator<Employee> pending = newHires.spliterator();

        // The team lead takes the first hire. An empty list skips the review.
        boolean reviewed = pending.tryAdvance(employee ->
                System.out.println("Team lead review: " + employee.name() + " (" + employee.department() + ")"));
        if (!reviewed) {
            System.out.println("No new hires today.");
            return;
        }

        // Continue from the same position so HR receives only the remaining hires.
        System.out.println("Hires left for HR: " + pending.getExactSizeIfKnown());
        pending.forEachRemaining(employee ->
                System.out.println("HR review: " + employee.name() + " (" + employee.department() + ")"));
    }
}
