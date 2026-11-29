package com.example.example.parallelstrem;

import java.util.List;

/**
 * Advanced 52. Build a pipeline first and then request its mapped results with a terminal
 * operation.
 *
 * Walkthrough: Build a pipeline whose mapper logs invocations. Trigger traversal by requesting the
 * mapped list.
 *
 * Use case: Defer transformations until a result is needed.
 * Interview point: Mapping starts during traversal. A terminal count on a sized source could elide
 * mapping altogether.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * Pipeline built
 * Mapping: fig
 * Mapping: plum
 * Mapping: fig
 * Mapping: pear
 * Lengths: [4, 3, 4, 3]
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream52LazyEvaluationDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Build a pipeline whose mapper logs invocations.
        var lengths = values.parallelStream().map(word -> {
            System.out.println("Mapping: " + word);
            return word.length();
        });
        System.out.println("Pipeline built");
        System.out.println("Lengths: " + lengths.toList());
    }
}
