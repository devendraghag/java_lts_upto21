package com.example.example.parallelstrem;

import java.util.List;

/**
 * Expert 63. Show why an initial business offset does not belong in an additive reduction
 * identity.
 *
 * Walkthrough: Use a deliberately non-neutral seed. Repeat with zero and apply the business offset
 * once.
 *
 * Use case: Apply a fixed invoice fee once after summing line items.
 * Interview point: A partition may start with the identity independently. Ten is not neutral under
 * addition.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Repeated seed: 64
 * Offset applied once: 24
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream63WrongReduceIdentityDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Use a deliberately non-neutral seed.
        int wrong = values.parallelStream().reduce(10, Integer::sum);
        int correct = 10 + values.parallelStream().reduce(0, Integer::sum);
        System.out.println("Repeated seed: " + wrong);
        System.out.println("Offset applied once: " + correct);
    }
}
