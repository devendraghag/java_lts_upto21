package com.example.example.parallelstrem;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Intermediate 23. Combine partition text using a delimiter while preserving list order.
 *
 * Walkthrough: Accumulate adjacent words with a separator. Add brackets to the combined result.
 *
 * Use case: Render a list of names in a report.
 * Interview point: Avoid appending to a shared StringBuilder from worker callbacks.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * Joined: [pear, fig, plum, fig]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream23JoiningDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Accumulate adjacent words with a separator.
        String line = values.parallelStream().collect(Collectors.joining(", ", "[", "]"));
        System.out.println("Joined: " + line);
    }
}
