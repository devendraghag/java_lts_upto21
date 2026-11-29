package com.example.example.parallelstrem;

import java.util.List;

/**
 * Easy 05. Set the whole pipeline to sequential mode before traversal.
 *
 * Walkthrough: Describe the doubling transformation. Select sequential mode before requesting
 * results.
 *
 * Use case: Run a pipeline serially when its input is small.
 * Interview point: Mode changes do not create a parallel first half and a serial second half.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Parallel after switch: false
 * Doubles: [8, 2, 6, 4, 8]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream05BackToSequentialDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Describe the doubling transformation.
        var stream = values.parallelStream().map(n -> n * 2).sequential();
        System.out.println("Parallel after switch: " + stream.isParallel());
        System.out.println("Doubles: " + stream.toList());
    }
}
