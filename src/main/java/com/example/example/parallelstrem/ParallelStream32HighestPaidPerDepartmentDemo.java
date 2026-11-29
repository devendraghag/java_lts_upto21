package com.example.example.parallelstrem;

import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

/**
 * Intermediate 32. Compare candidates for each department and keep the best record in that group.
 *
 * Walkthrough: Compare pay and then name to settle ties. Keep the winning employee for each key.
 *
 * Use case: Identify the highest-paid employee in each team.
 * Interview point: The tie breaker selects the lexicographically later name among equal salaries.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [PracticeEmployee[name=Amit, department=IT, salary=40000], PracticeEmployee[name=Rahul, department=HR, salary=60000], PracticeEmployee[name=Priya, department=IT, salary=75000], PracticeEmployee[name=Sneha, department=HR, salary=45000], PracticeEmployee[name=Vijay, department=IT, salary=90000]]
 * HR: Rahul
 * IT: Vijay
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream32HighestPaidPerDepartmentDemo {

    public static void main(String[] args) {
        List<PracticeEmployee> values = PracticeEmployee.sample();
        System.out.println("Input: " + values);

        // Compare pay and then name to settle ties.
        Comparator<PracticeEmployee> byPay = Comparator.comparingInt(PracticeEmployee::salary)
                .thenComparing(PracticeEmployee::name);
        var winners = values.parallelStream().collect(Collectors.toMap(
                PracticeEmployee::department, e -> e, BinaryOperator.maxBy(byPay), TreeMap::new));
        winners.forEach((team, winner) -> System.out.println(team + ": " + winner.name()));
    }
}
