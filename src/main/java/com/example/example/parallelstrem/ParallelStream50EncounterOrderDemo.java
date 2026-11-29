package com.example.example.parallelstrem;

import java.util.List;

/**
 * Advanced 50. Compare preserving list encounter order with allowing any result order.
 *
 * Walkthrough: Collect an ordered transformation. Repeat after removing the order requirement.
 *
 * Use case: Avoid paying for order when assembling a bag of metrics.
 * Interview point: unordered relaxes a constraint. It does not shuffle the elements.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * List encounter order: [4, 3, 4, 3]
 * Order requirement removed: [4, 3, 4, 3]
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream50EncounterOrderDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Collect an ordered transformation.
        var ordered = values.parallelStream().map(String::length).toList();
        var relaxed = values.parallelStream().unordered().map(String::length).toList();
        System.out.println("List encounter order: " + ordered);
        System.out.println("Order requirement removed: " + relaxed);
    }
}
