package com.example.example.parallelstrem;

import java.util.List;

/**
 * Intermediate 20. Discard the first element and keep the next three in encounter order.
 *
 * Walkthrough: Skip the first list position. Limit the remaining ordered result to three.
 *
 * Use case: Return an in-memory page of results.
 * Interview point: Ordered slicing may coordinate across chunk boundaries. Reversing skip and
 * limit changes the answer.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Page: [1, 3, 2]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream20SkipAndLimitDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Skip the first list position.
        System.out.println("Page: " + values.parallelStream().skip(1).limit(3).toList());
    }
}
