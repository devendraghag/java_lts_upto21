package com.example.example.parallelstrem;

import java.util.Comparator;
import java.util.List;

/**
 * Intermediate 18. Sort using natural order, then repeat using the reversed comparator.
 *
 * Walkthrough: Apply natural ordering to the first pipeline. Use the reversed comparator on a
 * fresh pipeline.
 *
 * Use case: Create ranked views of report values.
 * Interview point: Sorting requires a global view of the data even when comparison work can run in
 * parallel.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Ascending: [1, 2, 3, 4, 4]
 * Descending: [4, 4, 3, 2, 1]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream18SortBothWaysDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Apply natural ordering to the first pipeline.
        System.out.println("Ascending: " + values.parallelStream().sorted().toList());
        System.out.println("Descending: " + values.parallelStream().sorted(Comparator.reverseOrder()).toList());
    }
}
