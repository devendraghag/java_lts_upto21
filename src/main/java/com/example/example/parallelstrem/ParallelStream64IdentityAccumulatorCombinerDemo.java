package com.example.example.parallelstrem;

import java.util.List;

/**
 * Expert 64. Use an integer identity, a word-to-subtotal accumulator and a combiner for two
 * integer subtotals.
 *
 * Walkthrough: Accumulate word lengths into integer subtotals. Combine two subtotals by addition.
 *
 * Use case: Compute a scalar summary from records of another type.
 * Interview point: Combining a subtotal with the accumulated contribution of one word must equal
 * accumulating that word directly.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * Letter count: 14
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream64IdentityAccumulatorCombinerDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Accumulate word lengths into integer subtotals.
        int letters = values.parallelStream().reduce(
                0,
                (subtotal, word) -> subtotal + word.length(),
                Integer::sum);
        System.out.println("Letter count: " + letters);
    }
}
