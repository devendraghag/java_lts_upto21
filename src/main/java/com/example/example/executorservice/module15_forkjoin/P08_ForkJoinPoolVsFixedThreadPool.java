package com.example.example.executorservice.module15_forkjoin;

import java.util.stream.IntStream;
import java.util.concurrent.*;

/**
 * Topic: Fork Join Pool Vs Fixed Thread Pool
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Recursive work stealing can redistribute subranges.
 *
 * Why do we need it?
 * Split a CPU-bound array or numeric range across workers.
 *
 * How does it work internally?
 * A fixed pool can process explicitly partitioned independent ranges.
 *
 * Step-by-step execution:
 * 1. Compute a range with recursive stealing.
 * 2. Compute two fixed partitions separately.
 * 3. Compare totals.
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
 * Interview questions: What controls fork join pool vs fixed thread pool in this program? Which
 * part would you change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] 5050
 * [main] 5050
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P08_ForkJoinPoolVsFixedThreadPool {
    public static void main(String[] args) throws Exception {
        // Compute a range with recursive stealing.
        try (var stealing = new ForkJoinPool(2); var fixed = Executors.newFixedThreadPool(2)) {
            log(stealing.invoke(new RangeSum(1, 101, 8)));
            var left = fixed.submit(() -> IntStream.range(1, 51).sum());
            var right = fixed.submit(() -> IntStream.range(51, 101).sum());
            log(left.get() + right.get());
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
