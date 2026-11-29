package com.example.example.parallelstrem;

import java.util.ArrayList;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinTask;
import java.util.stream.IntStream;

/**
 * Advanced 47. Expose uneven partitions from one worker so peers can steal available work from its
 * deque.
 *
 * Walkthrough: Fork independent ranges from one worker. Join their sums and sample the pool's
 * steal estimate.
 * <pre>{@code
 * range -> fork left + compute right -> join -> combined value
 * }</pre>
 *
 * Use case: Balance uneven CPU partitions without assigning a worker to each one.
 * Interview point: Steal count is a pool estimate. The run does not guarantee a steal or identify
 * which task was stolen.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 16 independent ranges
 * Sum across partitions: 7486800
 * Estimated steals: 17
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream47WorkStealingDemo {

    public static void main(String[] args) {
        int partitions = 16;
        System.out.println("Input: " + partitions + " independent ranges");

        // Fork independent ranges from one worker.
        try (var pool = new ForkJoinPool(3)) {
            var total = pool.submit(() -> {
                var tasks = new ArrayList<ForkJoinTask<Integer>>();
                for (int i = 1; i <= partitions; i++) {
                    int end = i * 100;
                    tasks.add(ForkJoinTask.adapt(() -> IntStream.rangeClosed(1, end).sum()).fork());
                }
                return tasks.stream().mapToInt(ForkJoinTask::join).sum();
            }).join();
            System.out.println("Sum across partitions: " + total);
            System.out.println("Estimated steals: " + pool.getStealCount());
        }
    }
}
