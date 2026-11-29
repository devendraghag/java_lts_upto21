package com.example.example.executorservice.module15_forkjoin;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Fork Join Performance Comparison
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Small leaf thresholds increase splitting overhead.
 *
 * Why do we need it?
 * Split a CPU-bound array or numeric range across workers.
 *
 * How does it work internally?
 * JIT warm-up and processor availability influence these illustrative timings.
 *
 * Step-by-step execution:
 * 1. Change the leaf threshold.
 * 2. Time each complete reduction.
 * 3. Compare elapsed intervals and results.
 *
 * Architecture diagram:
 * <pre>{@code
 * Input -> split -> worker deques -> join -> result
 * }</pre>
 *
 * Real-world use case: Divide CPU work into independent ranges.
 *
 * Advantages: Idle peers can steal a ready partition.
 *
 * Disadvantages: Tiny partitions add scheduling and joining overhead.
 *
 * Common mistakes: Waiting on external I/O inside a recursive CPU task.
 *
 * Interview questions: Why can very small leaf tasks reduce performance?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] threshold=10 sum=4999950000 ns=22494200
 * [main] threshold=1000 sum=4999950000 ns=2902300
 * [main] threshold=100000 sum=4999950000 ns=333800
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P10_ForkJoinPerformanceComparison {
    public static void main(String[] args) throws Exception {
        // Change the leaf threshold.
        try (var pool = new ForkJoinPool(2)) {
            for (int threshold : List.of(10, 1000, 100000)) {
                long start = System.nanoTime();
                long answer = pool.invoke(new RangeSum(0, 100000, threshold));
                log("threshold=" + threshold + " sum=" + answer + " ns=" + (System.nanoTime() - start));
            }
        }
    }

    private static final class RangeSum extends RecursiveTask<Long> {
        private final int from, to, threshold;
        RangeSum(int from, int to, int threshold) {
            this.from = from;
            this.to = to;
            this.threshold = threshold;
        }
        @Override protected Long compute() {
            if (to - from <= threshold) {
                long total = 0;
                for (int n = from; n < to; n++) total += n;
                return total;
            }
            int mid = from + (to - from) / 2;
            var left = new RangeSum(from, mid, threshold);
            left.fork(); // Expose one half for another worker to steal.
            long right = new RangeSum(mid, to, threshold).compute();
            return left.join() + right;
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
