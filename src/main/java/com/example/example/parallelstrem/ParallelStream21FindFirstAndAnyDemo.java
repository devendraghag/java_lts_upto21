package com.example.example.parallelstrem;

import java.util.List;

/**
 * Intermediate 21. Search for an even value with either an encounter-order requirement or freedom
 * to return any match.
 *
 * Walkthrough: Search twice with the same predicate. Compare the first-match and any-match
 * contracts.
 *
 * Use case: Find one available candidate when several answers are valid.
 * Interview point: findAny may return the first match too. It is neither a random sampler nor a
 * stable selector.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * First even: Optional[4]
 * Any even: Optional[4]
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream21FindFirstAndAnyDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Search twice with the same predicate.
        System.out.println("First even: " + values.parallelStream().filter(n -> n % 2 == 0).findFirst());
        System.out.println("Any even: " + values.parallelStream().filter(n -> n % 2 == 0).findAny());
    }
}
