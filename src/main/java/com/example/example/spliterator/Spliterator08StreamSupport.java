package com.example.example.spliterator;
// JDK history: Spliterator was introduced in JDK 8.

import java.util.Arrays;
import java.util.List;
import java.util.stream.StreamSupport;

/**
 * Level 8: Build sequential and parallel streams from a spliterator.
 */
public class Spliterator08StreamSupport {
    public static void main(String[] args) {
        List<Integer> prices = Arrays.asList(10, 20, 30, 40);

        int sequentialTotal = StreamSupport.stream(prices.spliterator(), false)
                .mapToInt(Integer::intValue)
                .sum();
        // Start with a fresh spliterator. A parallel stream can split the work.
        int parallelTotal = StreamSupport.stream(prices.spliterator(), true)
                .mapToInt(Integer::intValue)
                .sum();

        System.out.println("Sequential total: " + sequentialTotal);
        System.out.println("Parallel total: " + parallelTotal);
    }
}
