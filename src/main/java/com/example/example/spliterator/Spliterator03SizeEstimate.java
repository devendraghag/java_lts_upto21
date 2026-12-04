package com.example.example.spliterator;
// JDK history: Spliterator was introduced in JDK 8.

import java.util.Arrays;
import java.util.Spliterator;

/**
 * Level 3: Observe how the remaining size changes as you consume elements.
 */
public class Spliterator03SizeEstimate {
    public static void main(String[] args) {
        Spliterator<String> colors = Arrays.asList("Red", "Green", "Blue").spliterator();

        System.out.println("Before traversal: " + colors.estimateSize());
        colors.tryAdvance(color -> System.out.println("Visited " + color));
        // This list spliterator tracks its remaining size exactly.
        System.out.println("After one visit: " + colors.estimateSize());
        colors.forEachRemaining(System.out::println);
        System.out.println("After all visits: " + colors.estimateSize());
    }
}
