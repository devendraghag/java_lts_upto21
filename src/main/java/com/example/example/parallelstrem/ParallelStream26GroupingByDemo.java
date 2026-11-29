package com.example.example.parallelstrem;

import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Intermediate 26. Classify words by length and combine the local maps produced by partitions.
 *
 * Walkthrough: Classify by length. Merge partial lists belonging to the same length.
 *
 * Use case: Organize related events by a classification key.
 * Interview point: Ordinary groupingBy can run safely in parallel. Merging many maps has a cost.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * By length: {3=[fig, fig], 4=[pear, plum]}
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream26GroupingByDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Classify by length.
        var groups = values.parallelStream().collect(Collectors.groupingBy(
                String::length, TreeMap::new, Collectors.toList()));
        System.out.println("By length: " + groups);
    }
}
