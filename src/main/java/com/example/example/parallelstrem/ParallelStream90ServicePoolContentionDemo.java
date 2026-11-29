package com.example.example.parallelstrem;

import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

/**
 * Real-world scenarios 90. Simulate four concurrent service handlers. In the first mode each
 * launches a parallel CPU pipeline; in the second each delegates a sequential pipeline to a
 * two-worker analytics pool.
 *
 * Walkthrough: Submit four concurrent service requests. Compare shared parallel pipelines with a
 * dedicated CPU pool.
 * <pre>{@code
 * requests -> handler threads -> shared parallel stream tasks -> responses
 *                          \-> dedicated CPU workers -> responses
 * }</pre>
 *
 * Use case: Compare worker isolation choices for CPU analytics in a Spring Boot-style request
 * service.
 * Interview point: Handlers contend for shared CPU in both modes. Isolation controls scheduling
 * capacity without adding cores. This Core Java simulation does not start Spring or a web server.
 * Timing: The helper warms up both variants and checks every result. JIT, GC and worker load
 * can change the measurements. Use JMH for reliable Java microbenchmarks.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 4 concurrent requests, each scanning 30000 records
 * Verified result: 12980
 * Request handlers use parallel streams median ns: 2270600
 * CPU jobs use two dedicated workers median ns: 6405700
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream90ServicePoolContentionDemo {

    public static void main(String[] args) {
        int requests = 4;
        int recordsPerRequest = 30000;
        System.out.println("Input: " + requests + " concurrent requests, each scanning " + recordsPerRequest + " records");

        // Submit four concurrent service requests.
        try (var handlers = Executors.newFixedThreadPool(requests);
             var analytics = Executors.newFixedThreadPool(2)) {
            StreamTiming.compare("Request handlers use parallel streams",
                    () -> batch(handlers, analytics, requests, recordsPerRequest, true),
                    "CPU jobs use two dedicated workers",
                    () -> batch(handlers, analytics, requests, recordsPerRequest, false));
        }
    }

    private static long batch(Executor handlers, Executor analytics, int requests, int size, boolean shared) {
        var replies = new ArrayList<CompletableFuture<Long>>();
        for (int id = 0; id < requests; id++) {
            replies.add(CompletableFuture.supplyAsync(() -> {
                if (shared) return IntStream.rangeClosed(2, size).parallel()
                        .filter(ParallelStream90ServicePoolContentionDemo::isPrime).count();
                return CompletableFuture.supplyAsync(() -> IntStream.rangeClosed(2, size)
                        .filter(ParallelStream90ServicePoolContentionDemo::isPrime).count(), analytics).join();
            }, handlers));
        }
        return replies.stream().mapToLong(CompletableFuture::join).sum();
    }

    private static boolean isPrime(int value) {
        if (value < 2) return false;
        for (int divisor = 2; divisor <= value / divisor; divisor++) {
            if (value % divisor == 0) return false;
        }
        return true;
    }
}
