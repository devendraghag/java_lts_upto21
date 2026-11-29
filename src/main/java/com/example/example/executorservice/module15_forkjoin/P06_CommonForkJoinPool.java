package com.example.example.executorservice.module15_forkjoin;

import java.util.concurrent.*;

/**
 * Topic: Common Fork Join Pool
 *
 * Difficulty: Advanced
 *
 * What is it?
 * The JVM owns the shared common pool.
 *
 * Why do we need it?
 * Split a CPU-bound array or numeric range across workers.
 *
 * How does it work internally?
 * Application code can await its tasks without taking lifecycle ownership.
 *
 * Step-by-step execution:
 * 1. Obtain the JVM-owned pool.
 * 2. Read target parallelism.
 * 3. Invoke a small range sum.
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
 * Interview questions: What controls common fork join pool in this program? Which part would you
 * change for a larger workload?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] parallelism=7
 * [main] 55
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P06_CommonForkJoinPool {
    public static void main(String[] args) throws Exception {
        // Obtain the JVM-owned pool.
        var common = ForkJoinPool.commonPool();
        log("parallelism=" + common.getParallelism());
        log(common.invoke(new RangeSum(1, 11, 2)));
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
