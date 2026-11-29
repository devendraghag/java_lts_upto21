package com.example.example.parallelstrem;

import java.util.stream.IntStream;

/**
 * Expert 77. Compare an ordered prefix with any 200 matching values. The count is the same and is
 * the intended result here.
 *
 * Walkthrough: Measure ordered and order-relaxed sample counts. Compare cardinality because sample
 * membership may differ.
 *
 * Use case: Cap a non-ordered diagnostic sample.
 * Interview point: The selected members can differ. Do not relax order if the business rule
 * requires the first matches. Warm-up and repeated nanoTime samples are illustrative. Use JMH for
 * microbenchmarks.
 * Timing: The helper warms up both variants and checks every result. JIT, GC and worker load
 * can change the measurements. Use JMH for reliable Java microbenchmarks.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 100000 candidates, sample size 200
 * Verified result: 200
 * Ordered sample size median ns: 694200
 * Unordered sample size median ns: 326800
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream77OrderedVsUnorderedDemo {

    public static void main(String[] args) {
        int end = 100000;
        System.out.println("Input: " + end + " candidates, sample size 200");

        // Measure ordered and order-relaxed sample counts.
        StreamTiming.compare("Ordered sample size", () -> IntStream.range(0, end).parallel()
                .filter(n -> n % 3 == 0).limit(200).count(),
                "Unordered sample size", () -> IntStream.range(0, end).parallel().unordered()
                        .filter(n -> n % 3 == 0).limit(200).count());
    }
}
