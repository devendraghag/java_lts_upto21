package com.example.example.spliterator;
// JDK history: Spliterator was introduced in JDK 8.

import java.util.Arrays;
import java.util.Spliterator;

/**
 * Level 2: Use forEachRemaining to finish a traversal.
 */
public class Spliterator02RemainingElements {
    public static void main(String[] args) {
        Spliterator<String> days = Arrays.asList("Monday", "Tuesday", "Wednesday").spliterator();

        days.tryAdvance(day -> System.out.println("First day: " + day));
        // Traversal resumes at Tuesday.
        days.forEachRemaining(day -> System.out.println("Remaining day: " + day));
        System.out.println("More days? " + days.tryAdvance(System.out::println));
    }
}
