package com.example.example.spliterator;
// JDK history: Spliterator was introduced in JDK 8.

import java.util.Arrays;
import java.util.Spliterator;

/**
 * Level 4: Split an ordered list and visit the two parts.
 */
public class Spliterator04FirstSplit {
    public static void main(String[] args) {
        Spliterator<Integer> remainder = Arrays.asList(10, 20, 30, 40).spliterator();
        Spliterator<Integer> prefix = remainder.trySplit();

        // A successful split transfers the first part to a new spliterator.
        // trySplit can return null when the source cannot split further.
        if (prefix != null) {
            prefix.forEachRemaining(n -> System.out.println("Returned part: " + n));
        }
        remainder.forEachRemaining(n -> System.out.println("Original part: " + n));
    }
}
