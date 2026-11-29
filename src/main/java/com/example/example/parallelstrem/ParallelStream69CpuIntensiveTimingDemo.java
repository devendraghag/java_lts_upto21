package com.example.example.parallelstrem;

import java.util.stream.IntStream;

/**
 * Expert 69. Primality tests are independent and CPU-bound. Enough work per element can amortize
 * scheduling overhead.
 *
 * Walkthrough: Apply the same primality test to each candidate. Verify identical counts across
 * timing trials.
 *
 * Use case: Count primes in a numeric analysis batch.
 * Interview point: Available cores, input distribution and JVM compilation affect timings. Warm-up
 * and repeated nanoTime samples are illustrative. Use JMH for microbenchmarks.
 * Timing: The helper warms up both variants and checks every result. JIT, GC and worker load
 * can change the measurements. Use JMH for reliable Java microbenchmarks.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: range 2..80000
 * Verified result: 7837
 * Sequential primes median ns: 9952900
 * Parallel primes median ns: 2831300
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream69CpuIntensiveTimingDemo {

    public static void main(String[] args) {
        int end = 80000;
        System.out.println("Input: " + "range 2.." + end);

        // Apply the same primality test to each candidate.
        StreamTiming.compare("Sequential primes",
                () -> IntStream.rangeClosed(2, end).filter(ParallelStream69CpuIntensiveTimingDemo::isPrime).count(),
                "Parallel primes",
                () -> IntStream.rangeClosed(2, end).parallel().filter(ParallelStream69CpuIntensiveTimingDemo::isPrime).count());
    }

    private static boolean isPrime(int value) {
        if (value < 2) return false;
        for (int divisor = 2; divisor <= value / divisor; divisor++) {
            if (value % divisor == 0) return false;
        }
        return true;
    }
}
