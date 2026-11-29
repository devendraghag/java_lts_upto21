package com.example.example.parallelstrem;

import java.util.List;

/**
 * Intermediate 29. Map each inner collection to a stream and flatten the values into one ordered
 * sequence.
 *
 * Walkthrough: Open one inner stream for each list. Collect the flattened values.
 *
 * Use case: Flatten line items from several orders.
 * Interview point: Empty inner lists contribute zero elements. Nested parallel streams add
 * unnecessary scheduling here.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [[red, blue], [], [green]]
 * Flattened: [red, blue, green]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream29FlattenListsDemo {

    public static void main(String[] args) {
        var values = List.of(List.of("red", "blue"), List.<String>of(), List.of("green"));
        System.out.println("Input: " + values);

        // Open one inner stream for each list.
        var colors = values.parallelStream().flatMap(List::stream).toList();
        System.out.println("Flattened: " + colors);
    }
}
