package com.example.example.parallelstrem;

import java.util.stream.IntStream;

/**
 * Expert 78. Trace a cheap per-element calculation through two stateful stages. Maintaining
 * distinctness and order can dominate useful work.
 *
 * Walkthrough: Build many repeated values. Time two stateful stages followed by a cheap sum.
 *
 * Use case: Decide whether to parallelize a short, ordered report.
 * Interview point: Input size alone cannot predict speedup. Run both variants on representative
 * hardware. Warm-up and repeated nanoTime samples are illustrative. Use JMH for microbenchmarks.
 * Timing: The helper warms up both variants and checks every result. JIT, GC and worker load
 * can change the measurements. Use JMH for reliable Java microbenchmarks.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 3000 values with 100 distinct keys
 * Verified result: 4950
 * Sequential distinct/sort median ns: 385600
 * Parallel distinct/sort median ns: 4377800
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream78CoordinationOverheadDemo {

    public static void main(String[] args) {
        var values = IntStream.range(0, 3000).map(i -> i % 100).boxed().toList();
        System.out.println("Input: " + values.size() + " values with 100 distinct keys");

        // Build many repeated values.
        StreamTiming.compare("Sequential distinct/sort", () -> values.stream().distinct().sorted()
                .mapToLong(Integer::longValue).sum(),
                "Parallel distinct/sort", () -> values.parallelStream().distinct().sorted()
                        .mapToLong(Integer::longValue).sum());
    }
}
