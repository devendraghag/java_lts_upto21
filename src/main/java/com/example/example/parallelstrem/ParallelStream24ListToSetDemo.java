package com.example.example.parallelstrem;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Intermediate 24. Collect unique words into a set. Sort only the displayed copy so output is easy
 * to check.
 *
 * Walkthrough: Collect into a set to remove repetitions. Sort a copy only for predictable display.
 *
 * Use case: Build a membership index for tags.
 * Interview point: toSet does not promise a particular set type or iteration order.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * Set (sorted for display): [fig, pear, plum]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream24ListToSetDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Collect into a set to remove repetitions.
        Set<String> unique = values.parallelStream().collect(Collectors.toSet());
        System.out.println("Set (sorted for display): " + new TreeSet<>(unique));
    }
}
