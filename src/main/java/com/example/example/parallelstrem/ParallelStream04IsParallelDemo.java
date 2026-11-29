package com.example.example.parallelstrem;

import java.util.List;

/**
 * Easy 04. Inspect the pipeline execution mode before using a terminal operation.
 *
 * Walkthrough: Create a fresh pipeline for each check. Inspect both flags without traversing the
 * list.
 *
 * Use case: Diagnose a stream supplied by another component.
 * Interview point: A true mode flag does not promise multiple threads will participate.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * stream(): false
 * parallelStream(): true
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream04IsParallelDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Create a fresh pipeline for each check.
        System.out.println("stream(): " + values.stream().isParallel());
        System.out.println("parallelStream(): " + values.parallelStream().isParallel());
    }
}
