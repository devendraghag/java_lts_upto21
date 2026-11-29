package com.example.example.parallelstrem;

import java.util.List;

/**
 * Easy 15. Merge partial statistics to obtain sum and average in one pass.
 *
 * Walkthrough: Create a primitive integer pipeline. Read both measures from one statistics object.
 *
 * Use case: Summarize daily counts.
 * Interview point: Averaging partition averages directly would give small and large partitions
 * equal weight.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Sum: 14, average: 2.8
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream15SumAndAverageDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Create a primitive integer pipeline.
        var stats = values.parallelStream().mapToInt(Integer::intValue).summaryStatistics();
        System.out.println("Sum: " + stats.getSum() + ", average: " + stats.getAverage());
    }
}
