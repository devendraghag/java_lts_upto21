package com.example.example.parallelstrem;

import java.util.stream.IntStream;

/**
 * Easy 02. Switch a numeric stream to parallel execution so independent ranges can contribute
 * subtotals.
 *
 * Walkthrough: Generate the range from one to five. Switch mode before reducing the range.
 *
 * Use case: Sum a generated sequence without boxing.
 * Interview point: Use parallel() on an existing stream. Collection.parallelStream() starts from a
 * collection.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: range 1..5
 * Sum: 15
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream02ParallelModeDemo {

    public static void main(String[] args) {
        int end = 5;
        System.out.println("Input: " + "range 1.." + end);

        // Generate the range from one to five.
        int total = IntStream.rangeClosed(1, end)
                .parallel()
                .sum();
        System.out.println("Sum: " + total);
    }
}
