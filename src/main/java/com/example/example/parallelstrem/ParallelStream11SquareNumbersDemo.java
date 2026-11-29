package com.example.example.parallelstrem;

import java.util.List;

/**
 * Easy 11. Map each input to one square without updating the source list.
 *
 * Walkthrough: Multiply each integer by itself. Gather the squares in encounter order.
 *
 * Use case: Transform independent numeric observations.
 * Interview point: Use long or exact arithmetic when larger inputs can overflow int.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Squares: [16, 1, 9, 4, 16]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream11SquareNumbersDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Multiply each integer by itself.
        var squares = values.parallelStream().map(n -> n * n).toList();
        System.out.println("Squares: " + squares);
    }
}
