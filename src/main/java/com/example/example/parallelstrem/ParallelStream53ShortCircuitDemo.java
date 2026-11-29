package com.example.example.parallelstrem;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

/**
 * Advanced 53. Count predicate invocations to see how anyMatch can stop after a decisive answer.
 *
 * Walkthrough: Count calls to a predicate that can decide early. Compare observed visits with
 * total input size.
 *
 * Use case: Detect whether any event triggers an alert.
 * Interview point: Other partitions may already be active. No exact visit count is guaranteed.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: range 1..100
 * Found multiple of seven: true
 * Predicate calls: 4
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream53ShortCircuitDemo {

    public static void main(String[] args) {
        int end = 100;
        System.out.println("Input: " + "range 1.." + end);

        // Count calls to a predicate that can decide early.
        var visits = new AtomicInteger();
        boolean found = IntStream.rangeClosed(1, end).parallel().anyMatch(n -> {
            visits.incrementAndGet();
            return n % 7 == 0;
        });
        System.out.println("Found multiple of seven: " + found);
        System.out.println("Predicate calls: " + visits.get());
    }
}
