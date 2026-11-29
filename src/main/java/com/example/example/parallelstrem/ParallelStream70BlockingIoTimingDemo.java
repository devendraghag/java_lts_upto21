package com.example.example.parallelstrem;

import java.util.stream.IntStream;

/**
 * Expert 70. Simulate blocking reads and compare the elapsed time when waits can overlap.
 *
 * Walkthrough: Simulate a finite wait per request. Check that overlapping waits preserve the
 * response checksum.
 *
 * Use case: Evaluate a batch of independent lookups.
 * Interview point: Faster completion here can occupy common workers needed by unrelated CPU jobs.
 * Limit external concurrency in real services. Warm-up and repeated nanoTime samples are
 * illustrative. Use JMH for microbenchmarks.
 * Timing: The helper warms up both variants and checks every result. JIT, GC and worker load
 * can change the measurements. Use JMH for reliable Java microbenchmarks.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 12 simulated 3 ms reads
 * Verified result: 132
 * Serial waits median ns: 39891900
 * Parallel waits median ns: 8572500
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream70BlockingIoTimingDemo {

    public static void main(String[] args) {
        int calls = 12;
        System.out.println("Input: " + calls + " simulated 3 ms reads");

        // Simulate a finite wait per request.
        StreamTiming.compare("Serial waits",
                () -> IntStream.range(0, calls).map(ParallelStream70BlockingIoTimingDemo::simulatedRead).sum(),
                "Parallel waits",
                () -> IntStream.range(0, calls).parallel().map(ParallelStream70BlockingIoTimingDemo::simulatedRead).sum());
    }

    private static int simulatedRead(int id) {
        try {
            Thread.sleep(3); // Model time waiting for a remote response.
            return id * 2;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Read interrupted", interrupted);
        }
    }
}
