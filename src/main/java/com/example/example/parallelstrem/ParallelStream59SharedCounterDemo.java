package com.example.example.parallelstrem;

import java.util.stream.IntStream;

/**
 * Expert 59. Compare a raced external counter with local totals combined by a reduction.
 *
 * Walkthrough: Increment the shared array element from callbacks. Compare with an independently
 * reduced count.
 *
 * Use case: Count processed records without losing increments.
 * Interview point: Capturing an effectively final array reference does not protect its elements.
 * The incorrect answer can occasionally look correct.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 10000 records
 * Shared counter: 10000
 * Reduction: 10000
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream59SharedCounterDemo {

    public static void main(String[] args) {
        int count = 10000;
        System.out.println("Input: " + count + " records");

        // Increment the shared array element from callbacks.
        int[] shared = {0};
        // Deliberately unsafe: ++ consists of a read, increment and write.
        IntStream.range(0, count).parallel().forEach(n -> shared[0]++);
        long reduced = IntStream.range(0, count).parallel().mapToLong(n -> 1L).sum();
        System.out.println("Shared counter: " + shared[0]);
        System.out.println("Reduction: " + reduced);
    }
}
