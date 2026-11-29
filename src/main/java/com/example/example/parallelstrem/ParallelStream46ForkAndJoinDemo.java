package com.example.example.parallelstrem;

import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

/**
 * Advanced 46. Implement a divide-and-conquer sum explicitly to see the scheduling pattern behind
 * parallel reduction.
 *
 * Walkthrough: Split each large range into adjacent halves. Combine partial sums and compare with
 * the stream reduction.
 * <pre>{@code
 * range -> fork left + compute right -> join -> combined value
 * }</pre>
 *
 * Use case: Aggregate independent numeric ranges.
 * Interview point: Fork one half, compute the other locally, then join. A leaf threshold limits
 * scheduling overhead.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Fork/join sum: 14
 * Stream sum: 14
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream46ForkAndJoinDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Split each large range into adjacent halves.
        try (var pool = new ForkJoinPool(2)) {
            int total = pool.invoke(new Sum(values, 0, values.size()));
            System.out.println("Fork/join sum: " + total);
        }
        System.out.println("Stream sum: " + values.parallelStream().mapToInt(Integer::intValue).sum());
    }

    private static final class Sum extends RecursiveTask<Integer> {
        private final List<Integer> values;
        private final int start, end;
        Sum(List<Integer> values, int start, int end) {
            this.values = values;
            this.start = start;
            this.end = end;
        }
        @Override protected Integer compute() {
            if (end - start <= 2) {
                int sum = 0;
                for (int i = start; i < end; i++) sum += values.get(i);
                return sum;
            }
            int middle = (start + end) / 2;
            var left = new Sum(values, start, middle);
            left.fork();
            int right = new Sum(values, middle, end).compute();
            return left.join() + right;
        }
    }
}
