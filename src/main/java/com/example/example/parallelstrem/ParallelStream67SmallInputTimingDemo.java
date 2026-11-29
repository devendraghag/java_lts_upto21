package com.example.example.parallelstrem;

import java.util.stream.IntStream;

/**
 * Expert 67. On a tiny batch, splitting and merging can cost more than summing the elements.
 *
 * Walkthrough: Prepare a small list outside the timed region. Run and compare both long sums with
 * the timing harness.
 *
 * Use case: Choose a processing mode for a numeric batch.
 * Interview point: Use identical inputs and consume the same long result in both trials. Warm-up
 * and repeated nanoTime samples are illustrative. Use JMH for microbenchmarks.
 * Timing: The helper warms up both variants and checks every result. JIT, GC and worker load
 * can change the measurements. Use JMH for reliable Java microbenchmarks.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 16 integers starting at zero
 * Verified result: 120
 * Sequential sum median ns: 12900
 * Parallel sum median ns: 134000
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream67SmallInputTimingDemo {

    public static void main(String[] args) {
        int count = 16;
        var values = IntStream.range(0, count).boxed().toList();
        System.out.println("Input: " + count + " integers starting at zero");

        // Prepare a small list outside the timed region.
        StreamTiming.compare("Sequential sum", () -> values.stream().mapToLong(Integer::longValue).sum(),
                "Parallel sum", () -> values.parallelStream().mapToLong(Integer::longValue).sum());
    }
}
