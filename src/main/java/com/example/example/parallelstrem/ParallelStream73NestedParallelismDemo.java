package com.example.example.parallelstrem;

import java.util.stream.IntStream;

/**
 * Expert 73. Parallelize independent outer groups, then repeat with the inner ranges also parallel
 * to expose extra task management.
 *
 * Walkthrough: Keep outer groups parallel in both variants. Change only the inner range's
 * execution mode.
 *
 * Use case: Process a hierarchy of batches and line items.
 * Interview point: Nested pipelines often compete for the same worker budget. More tasks do not
 * create more cores. Warm-up and repeated nanoTime samples are illustrative. Use JMH for
 * microbenchmarks.
 * Timing: The helper warms up both variants and checks every result. JIT, GC and worker load
 * can change the measurements. Use JMH for reliable Java microbenchmarks.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 24 groups of 800
 * Verified result: 7891200
 * One parallel level median ns: 220900
 * Two parallel levels median ns: 1012400
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream73NestedParallelismDemo {

    public static void main(String[] args) {
        int groups = 24, width = 800;
        System.out.println("Input: " + groups + " groups of " + width);

        // Keep outer groups parallel in both variants.
        StreamTiming.compare("One parallel level", () -> IntStream.range(0, groups).parallel()
                .mapToLong(g -> IntStream.range(0, width).mapToLong(i -> g + i).sum()).sum(),
                "Two parallel levels", () -> IntStream.range(0, groups).parallel()
                        .mapToLong(g -> IntStream.range(0, width).parallel().mapToLong(i -> g + i).sum()).sum());
    }
}
