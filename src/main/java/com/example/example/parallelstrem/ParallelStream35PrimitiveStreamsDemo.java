package com.example.example.parallelstrem;

import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * Intermediate 35. Use primitive pipelines for integer, long and decimal operations without boxing
 * each element.
 *
 * Walkthrough: Build integer, long and double pipelines. Use each primitive type's numeric
 * terminals.
 *
 * Use case: Summarize numeric telemetry.
 * Interview point: Floating-point arithmetic can change slightly when additions are regrouped.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: range 1..4, readings [1.5, 2.5, 3.5]
 * Int sum: 10, long squares: 30, double mean: 2.5
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream35PrimitiveStreamsDemo {

    public static void main(String[] args) {
        int end = 4;
        System.out.println("Input: " + "range 1.." + end + ", readings [1.5, 2.5, 3.5]");

        // Build integer, long and double pipelines.
        int countSum = IntStream.rangeClosed(1, end).parallel().sum();
        long squares = LongStream.rangeClosed(1, end).parallel().map(n -> n * n).sum();
        double mean = DoubleStream.of(1.5, 2.5, 3.5).parallel().average().orElseThrow();
        System.out.println("Int sum: " + countSum + ", long squares: " + squares + ", double mean: " + mean);
    }
}
