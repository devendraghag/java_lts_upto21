package com.example.example.parallelstrem;

import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Intermediate 25. Index each word by itself and resolve duplicate keys with a merge function.
 *
 * Walkthrough: Use each word as its own key. Merge collisions and display keys in sorted order.
 *
 * Use case: Build a lookup table from repeated catalog labels.
 * Interview point: The two-argument toMap throws on duplicate keys. Choose a merge rule valid
 * under regrouping.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * Lengths: {fig=3, pear=4, plum=4}
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream25ListToMapDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Use each word as its own key.
        var lengths = values.parallelStream().collect(Collectors.toMap(
                word -> word, String::length, Integer::max, TreeMap::new));
        System.out.println("Lengths: " + lengths);
    }
}
