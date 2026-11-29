package com.example.example.parallelstrem;

import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Real-world scenarios 81. Generate ten thousand immutable records and count eligible employees
 * per department in parallel.
 *
 * Walkthrough: Generate ten thousand independent records. Group only employees reaching the salary
 * threshold.
 *
 * Use case: Run a salary eligibility batch.
 * Interview point: Keep the sample generator outside the aggregation. No shared employee is
 * mutated.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 10000 employees, salaries 45000..54999
 * Eligible employees per team: {Team-0=1250, Team-1=1250, Team-2=1250, Team-3=1250}
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream81EmployeeBatchDemo {

    public static void main(String[] args) {
        var values = IntStream.range(0, 10000)
                .mapToObj(i -> new PracticeEmployee("Employee-" + i, "Team-" + (i % 4), 45000 + i))
                .toList();
        System.out.println("Input: " + values.size() + " employees, salaries 45000..54999");

        // Generate ten thousand independent records.
        var eligible = values.parallelStream().filter(e -> e.salary() >= 50000)
                .collect(Collectors.groupingBy(PracticeEmployee::department, TreeMap::new, Collectors.counting()));
        System.out.println("Eligible employees per team: " + eligible);
    }
}
