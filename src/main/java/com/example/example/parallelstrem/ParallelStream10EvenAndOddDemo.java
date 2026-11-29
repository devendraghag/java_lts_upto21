package com.example.example.parallelstrem;

import java.util.List;

/**
 * Easy 10. Filter each number independently and collect both groups in list order.
 *
 * Walkthrough: Keep elements whose remainder is zero. Repeat with the complementary predicate.
 *
 * Use case: Separate valid batches by numeric parity.
 * Interview point: Each terminal operation needs a fresh stream. A single partitioning collector
 * can produce both groups.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Even: [4, 2, 4]
 * Odd: [1, 3]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream10EvenAndOddDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Keep elements whose remainder is zero.
        System.out.println("Even: " + values.parallelStream().filter(n -> n % 2 == 0).toList());
        System.out.println("Odd: " + values.parallelStream().filter(n -> n % 2 != 0).toList());
    }
}
