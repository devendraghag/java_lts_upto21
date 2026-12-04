package com.example.example.spliterator;
// JDK history: Spliterator was introduced in JDK 8.

import java.util.Arrays;
import java.util.Spliterator;

/**
 * Level 1: Get a spliterator from a list and visit one element per call.
 */
public class Spliterator01BasicTraversal {
    public static void main(String[] args) {
        Spliterator<String> names = Arrays.asList("Asha", "Ravi").spliterator();

        // Each successful call passes one name to println and returns true.
        boolean visited = names.tryAdvance(System.out::println);
        System.out.println("Visited the first name? " + visited);
        names.tryAdvance(System.out::println);

        // Both names have been visited, so the action is skipped.
        System.out.println("Visited a third name? " + names.tryAdvance(System.out::println));
    }
}
