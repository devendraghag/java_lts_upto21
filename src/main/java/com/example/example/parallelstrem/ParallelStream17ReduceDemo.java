package com.example.example.parallelstrem;

import java.util.List;

/**
 * Intermediate 17. Multiply local products and merge them using the same operation.
 *
 * Walkthrough: Start each partial product at one. Merge partial products by multiplication.
 *
 * Use case: Combine independent integer factors.
 * Interview point: The multiplicative identity is one. Watch for integer overflow on larger
 * batches.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Product: 96
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream17ReduceDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Start each partial product at one.
        int product = values.parallelStream().reduce(1, (left, right) -> left * right);
        System.out.println("Product: " + product);
    }
}
