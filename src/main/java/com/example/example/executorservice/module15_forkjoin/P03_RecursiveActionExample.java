package com.example.example.executorservice.module15_forkjoin;

import java.util.Arrays;
import java.util.concurrent.*;

/**
 * Topic: Recursive Action
 *
 * Difficulty: Advanced
 *
 * What is it?
 * RecursiveAction performs side effects.
 *
 * Why do we need it?
 * Split a CPU-bound array or numeric range across workers.
 *
 * How does it work internally?
 * Splitting disjoint array ranges avoids write conflicts.
 *
 * Step-by-step execution:
 * 1. Split the array into disjoint ranges.
 * 2. Double individual elements.
 * 3. Print the changed array.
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
 * Interview questions: When is RecursiveAction preferable to RecursiveTask?
 *
 * Expected output:
 * One possible run:
 * <pre>
 * [main] [2, 4, 6, 8]
 * </pre>
 * Main prints these observations in program order. Values can depend on scheduling or inputs.
 */
public class P03_RecursiveActionExample {
    public static void main(String[] args) throws Exception {
        // Split the array into disjoint ranges.
        try (var pool = new ForkJoinPool(2)) {
            int[] values = {1, 2, 3, 4};
            pool.invoke(new DoubleRange(values, 0, values.length));
            log(Arrays.toString(values));
        }
    }

    private static final class DoubleRange extends RecursiveAction {
        final int[] values;
        final int from, to;
        DoubleRange(int[] values, int from, int to) { this.values = values; this.from = from; this.to = to; }
        protected void compute() {
            if (to - from == 1) { values[from] *= 2; return; }
            int mid = (from + to) / 2;
            invokeAll(new DoubleRange(values, from, mid), new DoubleRange(values, mid, to));
        }
    }

    private static void log(Object value) {
        Thread thread = Thread.currentThread();
        String name = thread.getName().isEmpty() ? "virtual-" + thread.threadId() : thread.getName();
        System.out.println("[" + name + "] " + value);
    }
}
