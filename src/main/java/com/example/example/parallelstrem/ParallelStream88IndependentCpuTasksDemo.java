package com.example.example.parallelstrem;

import java.util.List;
import java.util.stream.IntStream;

/**
 * Real-world scenarios 88. Run four independent prime-count jobs across outer partitions and keep
 * each job's inner loop sequential.
 *
 * Walkthrough: Parallelize the outer list of analysis jobs. Collect each job's numeric answer in
 * input order.
 *
 * Use case: Process independent simulation or analytics jobs.
 * Interview point: Different task sizes can leave a slow final partition. Measure the distribution
 * before adding more parallel levels.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [10000, 12000, 16000, 19000]
 * Prime counts in input order: [1229, 1438, 1862, 2158]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream88IndependentCpuTasksDemo {

    public static void main(String[] args) {
        var values = List.of(10000, 12000, 16000, 19000);
        System.out.println("Input: " + values);

        // Parallelize the outer list of analysis jobs.
        var results = values.parallelStream().map(end -> IntStream.rangeClosed(2, end)
                .filter(ParallelStream88IndependentCpuTasksDemo::isPrime).count()).toList();
        System.out.println("Prime counts in input order: " + results);
    }

    private static boolean isPrime(int value) {
        if (value < 2) return false;
        for (int divisor = 2; divisor <= value / divisor; divisor++) {
            if (value % divisor == 0) return false;
        }
        return true;
    }
}
