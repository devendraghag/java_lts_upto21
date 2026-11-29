package com.example.example.parallelstrem;

import java.util.List;

/**
 * Advanced 39. Consume one element, then drain the rest of the same cursor in bulk.
 *
 * Walkthrough: Advance past one item. Drain the remaining items from that cursor.
 * <pre>{@code
 * source -> spliterator -> prefix + remaining suffix -> element visits
 * }</pre>
 *
 * Use case: Process a header separately from the rest of a batch.
 * Interview point: forEachRemaining starts at the current position. A split child can drain its
 * own partition independently.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * Header: pear
 * Remaining: fig
 * Remaining: plum
 * Remaining: fig
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream39ForEachRemainingDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Advance past one item.
        var cursor = values.spliterator();
        cursor.tryAdvance(s -> System.out.println("Header: " + s));
        cursor.forEachRemaining(s -> System.out.println("Remaining: " + s));
    }
}
