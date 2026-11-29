package com.example.example.parallelstrem;

import java.util.List;
import java.util.Spliterator;
import java.util.Spliterators;

/**
 * Advanced 40. Compare a sized source with an iterator adapter whose remaining size is unknown.
 *
 * Walkthrough: Construct sized and unknown-size traversals. Compare estimates with exact-size
 * queries.
 * <pre>{@code
 * source -> spliterator -> prefix + remaining suffix -> element visits
 * }</pre>
 *
 * Use case: Decide whether an output buffer can be sized in advance.
 * Interview point: Long.MAX_VALUE can represent an unknown estimate. Exact size is -1 without
 * SIZED.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * List estimate/exact: 4/4
 * Unknown estimate/exact: 9223372036854775807/-1
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream40SizeEstimatesDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Construct sized and unknown-size traversals.
        var sized = values.spliterator();
        var unknown = Spliterators.spliteratorUnknownSize(values.iterator(), Spliterator.ORDERED);
        System.out.println("List estimate/exact: " + sized.estimateSize() + "/" + sized.getExactSizeIfKnown());
        System.out.println("Unknown estimate/exact: " + unknown.estimateSize() + "/" + unknown.getExactSizeIfKnown());
    }
}
