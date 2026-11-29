package com.example.example.parallelstrem;

import java.util.List;

/** Immutable sample payroll record shared by the employee lessons. Salaries use whole currency units. */
record PracticeEmployee(String name, String department, int salary) {

    static List<PracticeEmployee> sample() {
        return List.of(
                new PracticeEmployee("Amit", "IT", 40000),
                new PracticeEmployee("Rahul", "HR", 60000),
                new PracticeEmployee("Priya", "IT", 75000),
                new PracticeEmployee("Sneha", "HR", 45000),
                new PracticeEmployee("Vijay", "IT", 90000));
    }
}
