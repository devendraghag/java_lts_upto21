package com.example.example.parallelstrem;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Expert 76. Compare a side effect in peek with an explicit output-producing transformation that
 * leaves the source alone.
 *
 * Walkthrough: Observe how often peek runs during a sized count. Collect a new transformed list
 * and inspect the original.
 *
 * Use case: Produce derived records without corrupting source data.
 * Interview point: A sized count may skip traversal. Changing a non-concurrent source during
 * traversal violates non-interference.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Count / observed peek calls: 5 / 0
 * New values: [5, 2, 4, 3, 5]
 * Source after traversal: [4, 1, 3, 2, 4]
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream76SideEffectsAndInterferenceDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Observe how often peek runs during a sized count.
        var visited = new AtomicInteger();
        long count = values.parallelStream().peek(n -> visited.incrementAndGet()).count();
        System.out.println("Count / observed peek calls: " + count + " / " + visited.get());
        var transformed = values.parallelStream().map(n -> n + 1).toList();
        System.out.println("New values: " + transformed);
        System.out.println("Source after traversal: " + values);
    }
}
