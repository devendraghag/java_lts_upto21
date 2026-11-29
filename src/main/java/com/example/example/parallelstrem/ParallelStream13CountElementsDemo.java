package com.example.example.parallelstrem;

import java.util.List;

/**
 * Easy 13. Count matching elements by merging partition counts.
 *
 * Walkthrough: Filter by length before counting. Read the merged long count on the caller.
 *
 * Use case: Count records meeting a validation rule.
 * Interview point: count returns long. Counting an unfiltered sized source can skip traversal.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * At least four letters: 2
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream13CountElementsDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Filter by length before counting.
        long count = values.parallelStream().filter(s -> s.length() >= 4).count();
        System.out.println("At least four letters: " + count);
    }
}
