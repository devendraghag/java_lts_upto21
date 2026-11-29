package com.example.example.parallelstrem;

import java.util.List;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Expert 61. Use one atomic merge for each word in a concurrent frequency table.
 *
 * Walkthrough: Update each word's count using merge. Inspect the completed map after traversal.
 *
 * Use case: Update a live frequency index from independent events.
 * Interview point: A concurrent map does not make unrelated updates a transaction. Hot keys can
 * limit scaling.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * Occurrences: {fig=2, pear=1, plum=1}
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream61ConcurrentMapDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Update each word's count using merge.
        var counts = new ConcurrentHashMap<String, Long>();
        values.parallelStream().forEach(word -> counts.merge(word, 1L, Long::sum));
        System.out.println("Occurrences: " + new TreeMap<>(counts));
    }
}
