package com.example.example.parallelstrem;

import java.util.Locale;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Real-world scenarios 85. Gather count, total, average and maximum salary per department in one
 * parallel traversal.
 *
 * Walkthrough: Collect salary statistics in one pass. Format complete department summaries on the
 * caller.
 *
 * Use case: Prepare a department-level payroll report.
 * Interview point: Print after aggregation to keep output ordered and avoid serializing parallel
 * workers on the console.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [PracticeEmployee[name=Amit, department=IT, salary=40000], PracticeEmployee[name=Rahul, department=HR, salary=60000], PracticeEmployee[name=Priya, department=IT, salary=75000], PracticeEmployee[name=Sneha, department=HR, salary=45000], PracticeEmployee[name=Vijay, department=IT, salary=90000]]
 * HR: staff=2 total=105000 mean=52500.00 max=60000
 * IT: staff=3 total=205000 mean=68333.33 max=90000
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream85DepartmentSalaryReportDemo {

    public static void main(String[] args) {
        var values = PracticeEmployee.sample();
        System.out.println("Input: " + values);

        // Collect salary statistics in one pass.
        var report = values.parallelStream().collect(Collectors.groupingBy(PracticeEmployee::department,
                TreeMap::new, Collectors.summarizingInt(PracticeEmployee::salary)));
        report.forEach((department, s) -> System.out.printf(Locale.ROOT,
                "%s: staff=%d total=%d mean=%.2f max=%d%n",
                department, s.getCount(), s.getSum(), s.getAverage(), s.getMax()));
    }
}
