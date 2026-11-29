package com.example.example.parallelstrem;

import java.util.List;
import java.util.Locale;

/**
 * Easy 12. Convert each immutable string independently using a stable locale.
 *
 * Walkthrough: Convert text using a locale-independent rule. Collect the transformed labels.
 *
 * Use case: Normalize labels used as internal keys.
 * Interview point: The default locale can change text conversion across machines.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * Labels: [PEAR, FIG, PLUM, FIG]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream12UppercaseDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Convert text using a locale-independent rule.
        var labels = values.parallelStream().map(s -> s.toUpperCase(Locale.ROOT)).toList();
        System.out.println("Labels: " + labels);
    }
}
