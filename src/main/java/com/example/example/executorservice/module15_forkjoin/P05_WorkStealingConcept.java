package com.example.example.executorservice.module15_forkjoin;

import java.util.concurrent.*;

/**
 * Topic: Work Stealing Concept
 *
 * Difficulty: Advanced
 *
 * What is it?
 * Each worker can fork into its own deque.
 *
 * Why do we need it?
 * Split a CPU-bound array or numeric range across workers.
 *
 * How does it work internally?
 * Idle peers steal from another end. Steal count varies by scheduling.
 *
 * Step-by-step execution:
 * 1. Fork subranges for other workers.
 * 2. Log selected leaf executions.
 * 3. Read the approximate steal count.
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
 * Interview questions: Where does an idle fork/join worker find more work?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [ForkJoinPool-1-worker-1] leaf starts at 5000
 * [ForkJoinPool-1-worker-2] leaf starts at 0
 * [main] sum=49995000
 * [main] steals estimate=2
 * </pre>
 * Only ordering imposed by the code and synchronization is guaranteed. Independent workers can interleave.
 */
public class P05_WorkStealingConcept {
    public static void main(String[] args) throws Exception {
        // Fork subranges for other workers.
        try (var pool = new ForkJoinPool(2)) {
            log("sum=" + pool.invoke(new RangeSum(0, 10000, 50)));
            log("steals estimate=" + pool.getStealCount());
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
                if (from % 1000 == 0) log("leaf starts at " + from);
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
