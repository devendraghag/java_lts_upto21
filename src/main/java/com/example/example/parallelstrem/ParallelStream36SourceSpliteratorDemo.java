package com.example.example.parallelstrem;

import java.util.List;
import java.util.stream.StreamSupport;

/**
 * Advanced 36. Hand the list's traversal object to the parallel stream engine so it can split and
 * process disjoint parts.
 *
 * Walkthrough: Inspect the cursor's estimate. Let StreamSupport evaluate the cursor in parallel.
 * <pre>{@code
 * source -> spliterator -> prefix + remaining suffix -> element visits
 * }</pre>
 *
 * Use case: Connect a custom data source to stream operations.
 * Interview point: A Spliterator describes traversal and partitioning. It does not create any
 * threads.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Source estimate: 5
 * Parallel sum: 14
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream36SourceSpliteratorDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Inspect the cursor's estimate.
        var source = values.spliterator();
        System.out.println("Source estimate: " + source.estimateSize());
        int sum = StreamSupport.stream(source, true).mapToInt(Integer::intValue).sum();
        System.out.println("Parallel sum: " + sum);
    }
}
