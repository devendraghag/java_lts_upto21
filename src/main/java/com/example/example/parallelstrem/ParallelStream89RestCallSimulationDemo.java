package com.example.example.parallelstrem;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

/**
 * Real-world scenarios 89. Compare overlapping simulated REST waits on stream workers with three
 * dedicated client workers. Both produce the same response checksum.
 *
 * Walkthrough: Simulate identical request work in each approach. Compare checksums using a bounded
 * client executor.
 *
 * Use case: Choose an execution policy for a batch of remote lookups.
 * Interview point: No network is used. Real clients also need deadlines, bounded admission and
 * downstream connection limits. Use JMH for controlled microbenchmarks.
 * Timing: The helper warms up both variants and checks every result. JIT, GC and worker load
 * can change the measurements. Use JMH for reliable Java microbenchmarks.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 12 simulated REST requests
 * Verified result: 132
 * Parallel stream median ns: 7279900
 * Three HTTP workers median ns: 16037800
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream89RestCallSimulationDemo {

    public static void main(String[] args) {
        int calls = 12;
        System.out.println("Input: " + calls + " simulated REST requests");

        // Simulate identical request work in each approach.
        try (var executor = Executors.newFixedThreadPool(3)) {
            StreamTiming.compare("Parallel stream", () -> IntStream.range(0, calls).parallel()
                    .map(ParallelStream89RestCallSimulationDemo::simulatedRead).sum(),
                    "Three HTTP workers", () -> {
                        var replies = IntStream.range(0, calls).mapToObj(id ->
                                CompletableFuture.supplyAsync(() -> simulatedRead(id), executor)).toList();
                        return replies.stream().mapToInt(CompletableFuture::join).sum();
                    });
        }
    }

    private static int simulatedRead(int id) {
        try {
            Thread.sleep(3); // Model time waiting for a remote response.
            return id * 2;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Read interrupted", interrupted);
        }
    }
}
