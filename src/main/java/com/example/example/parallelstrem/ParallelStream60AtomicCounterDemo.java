package com.example.example.parallelstrem;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Expert 60. Use an atomic increment for a shared count and compare it with the stream's direct
 * count.
 *
 * Walkthrough: Increment an atomic counter for each match. Validate the same count with a stream
 * terminal.
 *
 * Use case: Count successful events when a shared live counter is truly required.
 * Interview point: Atomic updates give correctness but workers contend on one location. A
 * reduction usually expresses the aggregate more clearly.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Atomic / reduction: 3 / 3
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream60AtomicCounterDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Increment an atomic counter for each match.
        var counter = new AtomicInteger();
        values.parallelStream().filter(n -> n % 2 == 0).forEach(n -> counter.incrementAndGet());
        long count = values.parallelStream().filter(n -> n % 2 == 0).count();
        System.out.println("Atomic / reduction: " + counter.get() + " / " + count);
    }
}
