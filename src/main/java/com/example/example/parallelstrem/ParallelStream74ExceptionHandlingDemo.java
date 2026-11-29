package com.example.example.parallelstrem;

import java.util.List;

/**
 * Expert 74. Compare failing the whole terminal operation with converting expected parse errors
 * into per-record outcomes.
 *
 * Walkthrough: Catch failure at the batch boundary. Repeat with expected parse errors handled per
 * input.
 *
 * Use case: Keep valid rows while reporting rejected import records.
 * Interview point: Other tasks may already have run when one throws. Batch failure does not roll
 * back side effects.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [12, bad, 7]
 * Batch failed on invalid input
 * Per-record results: [12 -> 12, bad -> invalid, 7 -> 7]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream74ExceptionHandlingDemo {

    public static void main(String[] args) {
        var values = List.of("12", "bad", "7");
        System.out.println("Input: " + values);

        // Catch failure at the batch boundary.
        try {
            int sum = values.parallelStream().mapToInt(Integer::parseInt).sum();
            System.out.println("Sum: " + sum);
        } catch (NumberFormatException failed) {
            System.out.println("Batch failed on invalid input");
        }
        var checked = values.parallelStream().map(raw -> {
            try { return raw + " -> " + Integer.parseInt(raw); }
            catch (NumberFormatException invalid) { return raw + " -> invalid"; }
        }).toList();
        System.out.println("Per-record results: " + checked);
    }
}
