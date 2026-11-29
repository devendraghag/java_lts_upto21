package com.example.example.parallelstrem;

import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.Collectors;

/**
 * Advanced 48. Invoke the terminal operation inside a private fork/join task and observe thread
 * identities.
 *
 * Walkthrough: Create an application-owned pool. Evaluate the terminal operation inside its
 * submitted task.
 *
 * Use case: Investigate CPU workload isolation on a particular JDK.
 * Interview point: This behavior is implementation-specific. The Stream API has no executor
 * argument. Use explicit task submission when isolation is required by contract.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Observed threads: [ForkJoinPool-1-worker-1]
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream48CustomForkJoinPoolDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Create an application-owned pool.
        try (var pool = new ForkJoinPool(2)) {
            var workers = pool.submit(() -> values.parallelStream()
                    .map(n -> Thread.currentThread().getName())
                    .collect(Collectors.toCollection(TreeSet::new))).join();
            System.out.println("Observed threads: " + workers);
        }
    }
}
