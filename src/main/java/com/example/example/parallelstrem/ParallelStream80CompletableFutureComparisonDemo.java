package com.example.example.parallelstrem;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;

/**
 * Expert 80. Compute the same list using a parallel map and per-item asynchronous stages.
 *
 * Walkthrough: Collect a stream transformation. Build equivalent asynchronous stages, join and
 * compare.
 *
 * Use case: Choose an asynchronous dependency chain when later operations depend on earlier
 * responses.
 * Interview point: A stream terminal operation returns its completed aggregate. CompletableFuture
 * can represent completion and dependencies before the results are ready.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Stream / stages: [16, 1, 9, 4, 16] / [16, 1, 9, 4, 16]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream80CompletableFutureComparisonDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Collect a stream transformation.
        var squares = values.parallelStream().map(n -> n * n).toList();
        try (var executor = Executors.newFixedThreadPool(2)) {
            var stages = values.stream().map(n -> CompletableFuture.supplyAsync(() -> n, executor)
                    .thenApply(value -> value * value)).toList();
            var composed = stages.stream().map(CompletableFuture::join).toList();
            if (!squares.equals(composed)) throw new AssertionError("Different squares");
            System.out.println("Stream / stages: " + squares + " / " + composed);
        }
    }
}
