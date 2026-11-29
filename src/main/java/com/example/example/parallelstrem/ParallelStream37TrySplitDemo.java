package com.example.example.parallelstrem;

import java.util.Arrays;

/**
 * Advanced 37. Split an array cursor and visit both pieces on main to expose the boundary used for
 * parallel traversal.
 *
 * Walkthrough: Split once and retain the returned prefix. Drain both cursors to inspect their
 * disjoint regions.
 * <pre>{@code
 * source -> spliterator -> prefix + remaining suffix -> element visits
 * }</pre>
 *
 * Use case: Test that a partitioning scheme neither skips nor repeats records.
 * Interview point: A successful split transfers ownership of a disjoint part. trySplit can return
 * null.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [10, 20, 30, 40, 50, 60]
 * Prefix: 10
 * Prefix: 20
 * Prefix: 30
 * Suffix: 40
 * Suffix: 50
 * Suffix: 60
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream37TrySplitDemo {

    public static void main(String[] args) {
        int[] values = {10, 20, 30, 40, 50, 60};
        System.out.println("Input: " + Arrays.toString(values));

        // Split once and retain the returned prefix.
        var remainder = Arrays.spliterator(values);
        var prefix = remainder.trySplit();
        if (prefix != null) prefix.forEachRemaining((int n) -> System.out.println("Prefix: " + n));
        remainder.forEachRemaining((int n) -> System.out.println("Suffix: " + n));
    }
}
