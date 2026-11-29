package com.example.example.parallelstrem;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Intermediate 16. Filter qualifying words, transform them and gather partition results into one
 * list.
 *
 * Walkthrough: Filter words before transforming them. Let the collector merge the resulting lists.
 *
 * Use case: Build a normalized list of matching labels.
 * Interview point: A collector can use separate containers per task. Manually adding to one
 * ArrayList breaks that isolation.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * Labels: [PEAR, PLUM]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream16FilterMapCollectDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Filter words before transforming them.
        List<String> labels = values.parallelStream()
                .filter(s -> s.length() >= 4)
                .map(s -> s.toUpperCase(Locale.ROOT))
                .collect(Collectors.toList());
        System.out.println("Labels: " + labels);
    }
}
