package com.example.example.parallelstrem;

import java.util.List;

/**
 * Intermediate 22. Combine boolean tests and allow the traversal to end once its answer is known.
 *
 * Walkthrough: Ask each question on a fresh stream. Inspect the three boolean answers.
 *
 * Use case: Validate a batch of events.
 * Interview point: On empty input anyMatch is false, while allMatch and noneMatch are true.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Any odd: true
 * All positive: true
 * None negative: true
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream22MatchPredicatesDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Ask each question on a fresh stream.
        System.out.println("Any odd: " + values.parallelStream().anyMatch(n -> n % 2 != 0));
        System.out.println("All positive: " + values.parallelStream().allMatch(n -> n > 0));
        System.out.println("None negative: " + values.parallelStream().noneMatch(n -> n < 0));
    }
}
