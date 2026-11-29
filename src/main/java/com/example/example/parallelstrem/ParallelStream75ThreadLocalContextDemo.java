package com.example.example.parallelstrem;

import java.util.List;

/**
 * Expert 75. Read a caller's ThreadLocal inside a parallel callback and compare it with explicitly
 * captured immutable context.
 *
 * Walkthrough: Set context on the submitting thread. Compare worker-local reads with a captured
 * immutable value.
 *
 * Use case: Propagate a request ID into data transformations.
 * Interview point: Only work on the caller reliably sees its value here. The distribution of null
 * observations varies.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Thread-local observations: [ForkJoinPool.commonPool-worker-2=null, ForkJoinPool.commonPool-worker-1=null, ForkJoinPool.commonPool-worker-3=null, main=request-7, main=request-7]
 * Explicit context: [request-7/4, request-7/1, request-7/3, request-7/2, request-7/4]
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream75ThreadLocalContextDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Set context on the submitting thread.
        var context = new ThreadLocal<String>();
        context.set("request-7");
        try {
            var observations = values.parallelStream()
                    .map(n -> Thread.currentThread().getName() + "=" + context.get()).toList();
            System.out.println("Thread-local observations: " + observations);
            String captured = context.get();
            System.out.println("Explicit context: " + values.parallelStream()
                    .map(n -> captured + "/" + n).toList());
        } finally {
            context.remove();
        }
    }
}
