package com.example.example.parallelstrem;

import java.util.List;

/**
 * Expert 66. Subtracting partition results changes the arithmetic. Preserve the intended left-fold
 * result by summing all deductions first.
 *
 * Walkthrough: Compare two subtraction groupings explicitly. Reformulate the calculation as first
 * minus sum of deductions.
 *
 * Use case: Compute a starting balance followed by deductions.
 * Interview point: The invalid parallel answer may happen to match. The explicit groupings prove
 * the operator fails associativity.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Left fold / other grouping: -6 / 6
 * Invalid parallel reduction: -2
 * First minus sum of rest: -6
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream66SubtractionReductionDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Compare two subtraction groupings explicitly.
        int serial = values.stream().reduce((a, b) -> a - b).orElseThrow();
        int regrouped = (4 - 1) - ((3 - 2) - 4);
        int parallel = values.parallelStream().reduce((a, b) -> a - b).orElseThrow();
        int correct = values.getFirst() - values.parallelStream().skip(1).mapToInt(Integer::intValue).sum();
        System.out.println("Left fold / other grouping: " + serial + " / " + regrouped);
        System.out.println("Invalid parallel reduction: " + parallel);
        System.out.println("First minus sum of rest: " + correct);
    }
}
