package com.example.example.parallelstrem;

import java.util.List;

/**
 * Easy 14. Compare local candidates to find the smallest and largest values.
 *
 * Walkthrough: Use separate pipelines to inspect both extremes. Keep the empty-input case visible
 * through Optional.
 *
 * Use case: Inspect the bounds of a measurement set.
 * Interview point: An empty stream returns an empty Optional. A statistics collector can get both
 * extrema in one pass.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Min: Optional[1], max: Optional[4]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream14MinimumMaximumDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Use separate pipelines to inspect both extremes.
        var min = values.parallelStream().min(Integer::compareTo);
        var max = values.parallelStream().max(Integer::compareTo);
        System.out.println("Min: " + min + ", max: " + max);
    }
}
