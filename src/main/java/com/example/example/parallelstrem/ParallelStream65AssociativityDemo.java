package com.example.example.parallelstrem;

import java.util.List;
import java.util.stream.IntStream;

/**
 * Expert 65. Test whether regrouping operands preserves the result before selecting a parallel
 * reducer.
 *
 * Walkthrough: Evaluate two parenthesizations for each operator. Run the associative calculation
 * in parallel.
 *
 * Use case: Check that a custom aggregation can merge partial results.
 * Interview point: Associativity concerns parentheses. Commutativity concerns swapping operands.
 * Ordered string concatenation only needs the former.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [12, 4, 2]
 * Addition groupings: 18, 18
 * Division groupings: 1, 6
 * Parallel addition: 18
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream65AssociativityDemo {

    public static void main(String[] args) {
        int a = 12, b = 4, c = 2;
        System.out.println("Input: " + List.of(a, b, c));

        // Evaluate two parenthesizations for each operator.
        System.out.println("Addition groupings: " + ((a + b) + c) + ", " + (a + (b + c)));
        System.out.println("Division groupings: " + ((a / b) / c) + ", " + (a / (b / c)));
        System.out.println("Parallel addition: " + IntStream.of(a, b, c).parallel().reduce(0, Integer::sum));
    }
}
