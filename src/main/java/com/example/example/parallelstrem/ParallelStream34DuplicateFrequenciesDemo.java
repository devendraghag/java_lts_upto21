package com.example.example.parallelstrem;

import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Intermediate 34. Count all occurrences before selecting keys with a count above one.
 *
 * Walkthrough: Count occurrences by word. Show only entries whose count exceeds one.
 *
 * Use case: Find recurring identifiers in imported records.
 * Interview point: distinct removes repeated occurrences and cannot tell you their frequencies.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * Duplicate: fig=2
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream34DuplicateFrequenciesDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Count occurrences by word.
        var counts = values.parallelStream().collect(Collectors.groupingBy(
                word -> word, TreeMap::new, Collectors.counting()));
        counts.entrySet().stream().filter(entry -> entry.getValue() > 1)
                .forEach(entry -> System.out.println("Duplicate: " + entry));
    }
}
