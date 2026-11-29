package com.example.example.parallelstrem;

import java.util.IntSummaryStatistics;
import java.util.List;

/**
 * Advanced 54. Traverse the same values using a pull cursor, a splittable traversal and a
 * declarative reduction.
 *
 * Walkthrough: Sum the same list with three traversal styles. Compare all three completed results.
 *
 * Use case: Choose traversal control or higher-level composition according to the task.
 * Interview point: A Spliterator used from one caller stays sequential until a higher-level
 * algorithm distributes work.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Iterator / spliterator / stream: 14 / 14 / 14
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream54TraversalComparisonDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Sum the same list with three traversal styles.
        int iteratorSum = 0;
        var iterator = values.iterator();
        while (iterator.hasNext()) iteratorSum += iterator.next();
        var stats = new IntSummaryStatistics();
        values.spliterator().forEachRemaining(stats::accept);
        int parallel = values.parallelStream().mapToInt(Integer::intValue).sum();
        System.out.println("Iterator / spliterator / stream: " + iteratorSum + " / " + stats.getSum() + " / " + parallel);
    }
}
