package com.example.example.parallelstrem;

import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Advanced 49. Count elements by the thread that classifies each input in a parallel collector.
 *
 * Walkthrough: Classify inputs by the thread running the callback. Sum the counts to check the
 * distribution.
 *
 * Use case: Inspect load distribution before investigating skew.
 * Interview point: The sum is stable. Per-thread counts and even the set of participating threads
 * can change.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 1000 integers
 * Elements per participant: {ForkJoinPool.commonPool-worker-1=376, ForkJoinPool.commonPool-worker-2=125, ForkJoinPool.commonPool-worker-3=62, ForkJoinPool.commonPool-worker-4=156, main=281}
 * Accounted for: 1000
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream49ThreadDistributionDemo {

    public static void main(String[] args) {
        int end = 1000;
        System.out.println("Input: " + end + " integers");

        // Classify inputs by the thread running the callback.
        var counts = IntStream.range(0, end).parallel().boxed().collect(
                Collectors.groupingByConcurrent(n -> Thread.currentThread().getName(), Collectors.counting()));
        System.out.println("Elements per participant: " + new TreeMap<>(counts));
        System.out.println("Accounted for: " + counts.values().stream().mapToLong(Long::longValue).sum());
    }
}
