package com.example.example.parallelstrem;

import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Intermediate 27. Let a concurrent collector accumulate counts by key in a concurrent map.
 *
 * Walkthrough: Count words under a concurrent grouping collector. Sort keys only after
 * accumulation finishes.
 *
 * Use case: Count observations across several active categories.
 * Interview point: Hot keys can contend. Encounter order inside groups is not guaranteed.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * Counts by length: {3=2, 4=2}
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream27GroupingByConcurrentDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Count words under a concurrent grouping collector.
        var counts = values.parallelStream().collect(Collectors.groupingByConcurrent(
                String::length, Collectors.counting()));
        System.out.println("Counts by length: " + new TreeMap<>(counts));
    }
}
