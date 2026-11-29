package com.example.example.parallelstrem;

import java.util.List;

/**
 * Easy 03. Compare the same associative sum in both modes. Partitions can be added in different
 * groupings.
 *
 * Walkthrough: Use fresh streams for the two traversals. Compare their sums on the same input.
 *
 * Use case: Check a parallel calculation against a serial reference.
 * Interview point: Equal answers establish correctness for this input. They say nothing about
 * speed.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Sequential sum: 14
 * Parallel sum: 14
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream03SequentialVsParallelDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Use fresh streams for the two traversals.
        int serial = values.stream().mapToInt(Integer::intValue).sum();
        int parallel = values.parallelStream().mapToInt(Integer::intValue).sum();
        System.out.println("Sequential sum: " + serial);
        System.out.println("Parallel sum: " + parallel);
    }
}
