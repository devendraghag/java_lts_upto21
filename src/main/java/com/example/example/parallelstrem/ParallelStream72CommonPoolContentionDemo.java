package com.example.example.parallelstrem;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.IntStream;

/**
 * Expert 72. Start a background CPU batch while the caller runs another parallel pipeline. Submit
 * the background root to either the common pool or a private pool.
 *
 * Walkthrough: Run foreground and background CPU batches together. Change where the background
 * root is submitted.
 *
 * Use case: Investigate interference between two CPU-heavy requests.
 * Interview point: Private-pool stream behavior depends on the JDK implementation. Separate pools
 * still share processors. Warm-up and repeated nanoTime samples are illustrative. Use JMH for
 * microbenchmarks.
 * Timing: The helper warms up both variants and checks every result. JIT, GC and worker load
 * can change the measurements. Use JMH for reliable Java microbenchmarks.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: two prime counts up to 40000
 * Verified result: 8406
 * Both workloads share common workers median ns: 1584300
 * Background starts in private pool median ns: 2228200
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream72CommonPoolContentionDemo {

    public static void main(String[] args) {
        int end = 40000;
        System.out.println("Input: " + "two prime counts up to " + end);

        // Run foreground and background CPU batches together.
        try (var separate = new ForkJoinPool(2)) {
            StreamTiming.compare("Both workloads share common workers",
                    () -> together(ForkJoinPool.commonPool(), end),
                    "Background starts in private pool", () -> together(separate, end));
        }
    }

    private static long compute(int end) {
        return IntStream.rangeClosed(2, end).parallel().filter(ParallelStream72CommonPoolContentionDemo::isPrime).count();
    }

    private static long together(Executor executor, int end) {
        var background = CompletableFuture.supplyAsync(() -> compute(end), executor);
        return compute(end) + background.join();
    }

    private static boolean isPrime(int value) {
        if (value < 2) return false;
        for (int divisor = 2; divisor <= value / divisor; divisor++) {
            if (value % divisor == 0) return false;
        }
        return true;
    }
}
