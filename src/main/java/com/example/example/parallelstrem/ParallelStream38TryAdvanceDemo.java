package com.example.example.parallelstrem;

import java.util.List;

/**
 * Advanced 38. Drive the element-at-a-time traversal that a source can supply to a stream.
 *
 * Walkthrough: Ask the cursor to deliver one element per call. Check its return value again after
 * exhaustion.
 * <pre>{@code
 * source -> spliterator -> prefix + remaining suffix -> element visits
 * }</pre>
 *
 * Use case: Implement a cursor over decoded records.
 * Interview point: The cursor advances as it invokes the action. It cannot be rewound.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * Visited: pear
 * Visited: fig
 * Visited: plum
 * Visited: fig
 * Another advance: false
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream38TryAdvanceDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Ask the cursor to deliver one element per call.
        var cursor = values.spliterator();
        while (cursor.tryAdvance(s -> System.out.println("Visited: " + s))) {
            // Each successful call already delivered exactly one element.
        }
        System.out.println("Another advance: " + cursor.tryAdvance(System.out::println));
    }
}
