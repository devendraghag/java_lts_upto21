package com.example.example.executorservice.module15_forkjoin;

import java.util.List;
import java.util.concurrent.*;

/**
 * Topic: Divide And Conquer
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A split changes granularity while preserving the range sum.
 *
 * Why do we need it?
 * Split a CPU-bound array or numeric range across workers.
 *
 * How does it work internally?
 * Half-open ranges avoid double counting at boundaries.
 *
 * Step-by-step execution:
 * 1. Run one range with several leaf sizes.
 * 2. Observe identical sums.
 * 3. Compare splitting strategies.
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
 * Interview questions: Why use half-open ranges when splitting?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 528
 * [main] 528
 * [main] 528
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P04_DivideAndConquerExample {
    public static void main(String[] args) throws Exception {
        // Run one range with several leaf sizes.
        try (var pool = new ForkJoinPool(2)) {
            for (int threshold : List.of(1, 8, 32)) log(pool.invoke(new RangeSum(1, 33, threshold)));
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
