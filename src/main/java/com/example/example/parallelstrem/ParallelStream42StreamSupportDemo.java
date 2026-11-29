package com.example.example.parallelstrem;

import java.util.List;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.stream.StreamSupport;

/**
 * Advanced 42. Adapt an iterator-backed source into a parallel stream using the boolean mode
 * argument.
 *
 * Walkthrough: Adapt the legacy iterator to a spliterator. Set the parallel flag and map word
 * lengths.
 * <pre>{@code
 * source -> spliterator -> prefix + remaining suffix -> element visits
 * }</pre>
 *
 * Use case: Integrate a legacy iterator with modern transformations.
 * Interview point: An adapter may split by buffering batches. Parallel mode alone does not make a
 * source cheap to split.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * Parallel: true
 * Lengths: [4, 3, 4, 3]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream42StreamSupportDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Adapt the legacy iterator to a spliterator.
        var source = Spliterators.spliteratorUnknownSize(values.iterator(), Spliterator.ORDERED);
        var stream = StreamSupport.stream(source, true);
        System.out.println("Parallel: " + stream.isParallel());
        System.out.println("Lengths: " + stream.map(String::length).toList());
    }
}
