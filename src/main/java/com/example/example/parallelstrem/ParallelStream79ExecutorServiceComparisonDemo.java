package com.example.example.parallelstrem;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

/**
 * Expert 79. Compare a data-parallel map with explicit task admission and Future collection on two
 * owned workers.
 *
 * Walkthrough: Map the input using a parallel stream. Submit equivalent Callables and compare
 * their returned list.
 *
 * Use case: Choose between a CPU transformation and a service that schedules separately tracked
 * work.
 * Interview point: ExecutorService gives control of pool lifecycle and individual task handles. A
 * stream describes a bulk transformation.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Stream / executor: [16, 1, 9, 4, 16] / [16, 1, 9, 4, 16]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream79ExecutorServiceComparisonDemo {

    public static void main(String[] args) throws Exception {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Map the input using a parallel stream.
        var squares = values.parallelStream().map(n -> n * n).toList();
        try (var executor = Executors.newFixedThreadPool(2)) {
            var jobs = values.stream().<Callable<Integer>>map(n -> () -> n * n).toList();
            var explicit = new ArrayList<Integer>();
            for (var future : executor.invokeAll(jobs)) explicit.add(future.get());
            if (!squares.equals(explicit)) throw new AssertionError("Different squares");
            System.out.println("Stream / executor: " + squares + " / " + explicit);
        }
    }
}
