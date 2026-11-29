package com.example.example.parallelstrem;

import java.util.List;

/**
 * Easy 01. Create a parallel pipeline directly from a collection. A terminal operation requests
 * its elements.
 *
 * Walkthrough: Obtain the collection's parallel pipeline. Read its mode before collecting the
 * ordered values.
 *
 * Use case: Start a batch transformation on an in-memory list.
 * Interview point: Creating the stream alone does not start visiting elements.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Parallel: true
 * Elements: [4, 1, 3, 2, 4]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream01CollectionFactoryDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Obtain the collection's parallel pipeline.
        var stream = values.parallelStream();
        System.out.println("Parallel: " + stream.isParallel());
        System.out.println("Elements: " + stream.toList());
    }
}
