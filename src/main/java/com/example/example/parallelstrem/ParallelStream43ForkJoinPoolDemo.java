package com.example.example.parallelstrem;

import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;

/**
 * Advanced 43. Observe participants in parallel evaluation and compare them with the common pool
 * target.
 *
 * Walkthrough: Read the common pool target. Collect thread names from inside actual stream
 * callbacks.
 *
 * Use case: Investigate process-wide CPU work sharing.
 * Interview point: OpenJDK commonly schedules stream tasks through fork/join. Worker names and
 * caller participation may vary.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Common pool target: 7
 * Observed participants: [main]
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream43ForkJoinPoolDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Read the common pool target.
        var common = ForkJoinPool.commonPool();
        System.out.println("Common pool target: " + common.getParallelism());
        var names = values.parallelStream().map(n -> Thread.currentThread().getName())
                .collect(Collectors.toCollection(TreeSet::new));
        System.out.println("Observed participants: " + names);
    }
}
