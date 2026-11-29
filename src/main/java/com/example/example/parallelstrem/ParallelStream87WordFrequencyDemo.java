package com.example.example.parallelstrem;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Real-world scenarios 87. Tokenize each line independently and merge counts for identical
 * normalized words.
 *
 * Walkthrough: Normalize case and tokenize each line. Flatten tokens and count each word.
 *
 * Use case: Build a small text index.
 * Interview point: This simple token rule targets English letters. Other languages need a
 * different tokenizer.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [Java streams, Java tasks!, Parallel streams process tasks.]
 * Word frequencies: {java=2, parallel=1, process=1, streams=2, tasks=2}
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream87WordFrequencyDemo {

    public static void main(String[] args) {
        var values = List.of("Java streams, Java tasks!", "Parallel streams process tasks.");
        System.out.println("Input: " + values);

        // Normalize case and tokenize each line.
        var counts = values.parallelStream()
                .flatMap(line -> Arrays.stream(line.toLowerCase(Locale.ROOT).split("[^a-z]+")))
                .filter(word -> !word.isEmpty())
                .collect(Collectors.groupingBy(word -> word, TreeMap::new, Collectors.counting()));
        System.out.println("Word frequencies: " + counts);
    }
}
