package com.example.example.parallelstrem;

import java.util.List;

/**
 * Intermediate 19. Keep the first encounter of each equal word in an ordered pipeline.
 *
 * Walkthrough: Compare elements using their equality contract. Collect the first appearance of
 * each distinct word.
 *
 * Use case: Deduplicate tags while preserving their first appearance.
 * Interview point: Objects need consistent equals and hashCode. Stable duplicate removal costs
 * coordination.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * Unique: [pear, fig, plum]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream19DistinctDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Compare elements using their equality contract.
        System.out.println("Unique: " + values.parallelStream().distinct().toList());
    }
}
