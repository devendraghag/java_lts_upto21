package com.example.example.parallelstrem;

import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Intermediate 31. Group records by department and project only employee names downstream.
 *
 * Walkthrough: Use department as the classification key. Map each record to its name within its
 * group.
 *
 * Use case: Build a department directory.
 * Interview point: A downstream collector controls what each group stores.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [PracticeEmployee[name=Amit, department=IT, salary=40000], PracticeEmployee[name=Rahul, department=HR, salary=60000], PracticeEmployee[name=Priya, department=IT, salary=75000], PracticeEmployee[name=Sneha, department=HR, salary=45000], PracticeEmployee[name=Vijay, department=IT, salary=90000]]
 * Teams: {HR=[Rahul, Sneha], IT=[Amit, Priya, Vijay]}
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream31EmployeesByDepartmentDemo {

    public static void main(String[] args) {
        List<PracticeEmployee> values = PracticeEmployee.sample();
        System.out.println("Input: " + values);

        // Use department as the classification key.
        var teams = values.parallelStream().collect(Collectors.groupingBy(
                PracticeEmployee::department, TreeMap::new,
                Collectors.mapping(PracticeEmployee::name, Collectors.toList())));
        System.out.println("Teams: " + teams);
    }
}
