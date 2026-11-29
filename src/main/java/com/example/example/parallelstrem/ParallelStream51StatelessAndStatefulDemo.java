package com.example.example.parallelstrem;

import java.util.List;

/**
 * Advanced 51. Map each value using only that value. Then use distinct and sorted, which need
 * information about other inputs.
 *
 * Walkthrough: Transform each number independently. Deduplicate and sort the complete result.
 *
 * Use case: Prepare a sorted index of unique measurements.
 * Interview point: Stateful stages can buffer or coordinate across partitions. Their cost may
 * dominate local transformations.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Unique sorted doubles: [2, 4, 6, 8]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream51StatelessAndStatefulDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Transform each number independently.
        var result = values.parallelStream()
                .map(n -> n * 2)
                .distinct()
                .sorted()
                .toList();
        System.out.println("Unique sorted doubles: " + result);
    }
}
