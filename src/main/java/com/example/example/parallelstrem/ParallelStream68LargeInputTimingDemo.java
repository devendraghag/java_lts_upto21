package com.example.example.parallelstrem;

import java.util.stream.IntStream;

/**
 * Expert 68. A larger batch gives partitions more work, but memory bandwidth can limit the
 * benefit.
 *
 * Walkthrough: Prepare a larger list outside the timed region. Time the same reduction under both
 * modes.
 *
 * Use case: Choose a processing mode for a numeric batch.
 * Interview point: Use identical inputs and consume the same long result in both trials. Warm-up
 * and repeated nanoTime samples are illustrative. Use JMH for microbenchmarks.
 * Timing: The helper warms up both variants and checks every result. JIT, GC and worker load
 * can change the measurements. Use JMH for reliable Java microbenchmarks.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 500000 integers starting at zero
 * Verified result: 124999750000
 * Sequential sum median ns: 1435100
 * Parallel sum median ns: 1130900
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream68LargeInputTimingDemo {

    public static void main(String[] args) {
        int count = 500000;
        var values = IntStream.range(0, count).boxed().toList();
        System.out.println("Input: " + count + " integers starting at zero");

        // Prepare a larger list outside the timed region.
        StreamTiming.compare("Sequential sum", () -> values.stream().mapToLong(Integer::longValue).sum(),
                "Parallel sum", () -> values.parallelStream().mapToLong(Integer::longValue).sum());
    }
}
