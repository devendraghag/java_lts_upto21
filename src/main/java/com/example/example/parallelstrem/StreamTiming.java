package com.example.example.parallelstrem;

import java.util.Arrays;
import java.util.function.LongSupplier;

/** Small illustrative comparison. Use JMH with separate JVM forks for microbenchmarking. */
final class StreamTiming {
    private StreamTiming() {
    }

    static void compare(String firstName, LongSupplier first, String secondName, LongSupplier second) {
        long reference = first.getAsLong();
        for (int round = 0; round < 2; round++) {
            check(reference, second.getAsLong());
            check(reference, first.getAsLong());
        }

        long[] firstTimes = new long[5];
        long[] secondTimes = new long[5];
        for (int round = 0; round < firstTimes.length; round++) {
            // Alternate measurement order to reduce systematic first-run advantage.
            if (round % 2 == 0) {
                firstTimes[round] = measure(first, reference);
                secondTimes[round] = measure(second, reference);
            } else {
                secondTimes[round] = measure(second, reference);
                firstTimes[round] = measure(first, reference);
            }
        }
        Arrays.sort(firstTimes);
        Arrays.sort(secondTimes);
        System.out.println("Verified result: " + reference);
        System.out.println(firstName + " median ns: " + firstTimes[firstTimes.length / 2]);
        System.out.println(secondName + " median ns: " + secondTimes[secondTimes.length / 2]);
    }

    private static long measure(LongSupplier operation, long reference) {
        long start = System.nanoTime();
        long result = operation.getAsLong();
        long elapsed = System.nanoTime() - start;
        check(reference, result);
        return elapsed;
    }

    private static void check(long reference, long result) {
        if (reference != result) throw new AssertionError("Expected " + reference + ", got " + result);
    }
}
