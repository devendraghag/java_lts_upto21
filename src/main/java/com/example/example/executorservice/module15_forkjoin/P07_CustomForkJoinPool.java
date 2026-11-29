package com.example.example.executorservice.module15_forkjoin;

import java.util.concurrent.*;

/**
 * Topic: Custom Fork Join Pool
 *
 * Difficulty: Advanced
 *
 * What is it?
 * A dedicated pool supplies its own target parallelism and isolates recursive jobs from
 * common-pool traffic.
 *
 * Why do we need it?
 * Split a CPU-bound array or numeric range across workers.
 *
 * How does it work internally?
 * A dedicated pool supplies its own target parallelism and isolates recursive jobs from
 * common-pool traffic.
 *
 * Step-by-step execution:
 * 1. Set private target parallelism.
 * 2. Invoke the recursive computation.
 * 3. Release the private pool.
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
 * Interview questions: What controls custom fork join pool in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] parallelism=2
 * [main] 5050
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P07_CustomForkJoinPool {
    public static void main(String[] args) throws Exception {
        // Set private target parallelism.
        try (var pool = new ForkJoinPool(2)) {
            log("parallelism=" + pool.getParallelism());
            log(pool.invoke(new RangeSum(1, 101, 8)));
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
