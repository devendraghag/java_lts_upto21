package com.example.example.parallelstrem;

import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Intermediate 33. Accumulate a sum and count per department, then divide after merging.
 *
 * Walkthrough: Group by department before averaging. Merge salary sums and counts through the
 * collector.
 *
 * Use case: Compare compensation by department.
 * Interview point: Averaging subgroup means can bias the total when their counts differ.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [PracticeEmployee[name=Amit, department=IT, salary=40000], PracticeEmployee[name=Rahul, department=HR, salary=60000], PracticeEmployee[name=Priya, department=IT, salary=75000], PracticeEmployee[name=Sneha, department=HR, salary=45000], PracticeEmployee[name=Vijay, department=IT, salary=90000]]
 * Average salaries: {HR=52500.0, IT=68333.33333333333}
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream33AverageSalaryByDepartmentDemo {

    public static void main(String[] args) {
        List<PracticeEmployee> values = PracticeEmployee.sample();
        System.out.println("Input: " + values);

        // Group by department before averaging.
        var means = values.parallelStream().collect(Collectors.groupingBy(
                PracticeEmployee::department, TreeMap::new, Collectors.averagingInt(PracticeEmployee::salary)));
        System.out.println("Average salaries: " + means);
    }
}
