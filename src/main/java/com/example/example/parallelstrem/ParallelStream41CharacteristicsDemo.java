package com.example.example.parallelstrem;

import java.util.List;
import java.util.Spliterator;
import java.util.TreeSet;

/**
 * Advanced 41. Read source guarantees from the cursor before choosing a traversal strategy.
 *
 * Walkthrough: Build an ordered set with distinct keys. Test its cursor's individual
 * characteristic flags.
 * <pre>{@code
 * source -> spliterator -> prefix + remaining suffix -> element visits
 * }</pre>
 *
 * Use case: Describe an ordered index to downstream algorithms.
 * Interview point: Characteristics are promises. A false SIZED or DISTINCT claim can invalidate
 * stream optimizations.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [1, 2, 3]
 * Ordered: true
 * Sorted: true
 * Distinct: true
 * Sized: true
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream41CharacteristicsDemo {

    public static void main(String[] args) {
        var values = new TreeSet<>(List.of(3, 1, 2, 2));
        System.out.println("Input: " + values);

        // Build an ordered set with distinct keys.
        var cursor = values.spliterator();
        System.out.println("Ordered: " + cursor.hasCharacteristics(Spliterator.ORDERED));
        System.out.println("Sorted: " + cursor.hasCharacteristics(Spliterator.SORTED));
        System.out.println("Distinct: " + cursor.hasCharacteristics(Spliterator.DISTINCT));
        System.out.println("Sized: " + cursor.hasCharacteristics(Spliterator.SIZED));
    }
}
