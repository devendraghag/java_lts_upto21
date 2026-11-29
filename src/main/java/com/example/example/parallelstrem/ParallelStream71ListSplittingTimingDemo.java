package com.example.example.parallelstrem;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Spliterator;
import java.util.stream.IntStream;

/**
 * Expert 71. Time partitioning the same values down to small leaves; sum leaf sizes to check
 * coverage. Array cursors split index ranges while linked sources may copy batches.
 *
 * Walkthrough: Build equal array-backed and linked sources. Recursively split each cursor to a
 * common leaf threshold.
 *
 * Use case: Choose an in-memory source for repeated partitioned processing.
 * Interview point: This experiment times cursor splitting and size accounting without a worker
 * pool. Full pipeline timing includes traversal too. Warm-up and repeated nanoTime samples are
 * illustrative. Use JMH for microbenchmarks.
 * Timing: The helper warms up both variants and checks every result. JIT, GC and worker load
 * can change the measurements. Use JMH for reliable Java microbenchmarks.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 32768 identical values in each list
 * Verified result: 32768
 * ArrayList split median ns: 16600
 * LinkedList split median ns: 487000
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream71ListSplittingTimingDemo {

    public static void main(String[] args) {
        var array = new ArrayList<>(IntStream.range(0, 32768).boxed().toList());
        var linked = new LinkedList<>(array);
        System.out.println("Input: " + array.size() + " identical values in each list");

        // Build equal array-backed and linked sources.
        long reference = array.stream().mapToLong(Integer::longValue).sum();
        if (linked.parallelStream().mapToLong(Integer::longValue).sum() != reference) {
            throw new AssertionError("Traversal changed the input");
        }
        StreamTiming.compare("ArrayList split", () -> splitAndCount(array.spliterator()),
                "LinkedList split", () -> splitAndCount(linked.spliterator()));
    }

    private static long splitAndCount(Spliterator<Integer> rest) {
        if (rest.estimateSize() <= 256) return rest.estimateSize();
        var prefix = rest.trySplit();
        if (prefix == null) return rest.estimateSize();
        return splitAndCount(prefix) + splitAndCount(rest);
    }
}
