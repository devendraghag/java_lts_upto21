package com.example.example.executorservice.module15_forkjoin;

import java.util.concurrent.*;

/**
 * Topic: Parallel Sum Calculation
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Use long subtotals so the sum of one hundred thousand integers fits.
 *
 * Why do we need it?
 * Split a CPU-bound array or numeric range across workers.
 *
 * How does it work internally?
 * Joining combines independently computed halves.
 *
 * Step-by-step execution:
 * 1. Split a large range.
 * 2. Accumulate each subtotal as long.
 * 3. Check against the expected total.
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
 * Interview questions: What controls parallel sum calculation in this program? Which part would
 * you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] sum=5000050000
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P11_ParallelSumCalculation {
    public static void main(String[] args) throws Exception {
        // Split a large range.
        try (var pool = new ForkJoinPool(2)) {
            long answer = pool.invoke(new RangeSum(1, 100001, 512));
            log("sum=" + answer);
            if (answer != 5000050000L) throw new AssertionError(answer);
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
