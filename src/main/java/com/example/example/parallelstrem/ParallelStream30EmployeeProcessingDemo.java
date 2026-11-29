package com.example.example.parallelstrem;

import java.util.List;

/**
 * Intermediate 30. Evaluate salary criteria without changing the employee records.
 *
 * Walkthrough: Filter the records using their salary. Project employee names into the output list.
 *
 * Use case: Select employees eligible for a review.
 * Interview point: Transform immutable input into new results. Mutating employees can affect other
 * readers.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [PracticeEmployee[name=Amit, department=IT, salary=40000], PracticeEmployee[name=Rahul, department=HR, salary=60000], PracticeEmployee[name=Priya, department=IT, salary=75000], PracticeEmployee[name=Sneha, department=HR, salary=45000], PracticeEmployee[name=Vijay, department=IT, salary=90000]]
 * Qualifying employees: [Rahul, Priya, Vijay]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream30EmployeeProcessingDemo {

    public static void main(String[] args) {
        List<PracticeEmployee> values = PracticeEmployee.sample();
        System.out.println("Input: " + values);

        // Filter the records using their salary.
        var names = values.parallelStream().filter(e -> e.salary() >= 60000)
                .map(PracticeEmployee::name).toList();
        System.out.println("Qualifying employees: " + names);
    }
}
