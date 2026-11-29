package com.example.example.parallelstrem;

import java.util.List;

/**
 * Easy 07. Read the thread name inside the action to see who actually visits each value.
 *
 * Walkthrough: Capture the current thread inside the callback. Compare the printed names across
 * elements.
 *
 * Use case: Diagnose worker participation in a CPU pipeline.
 * Interview point: The caller can participate. Neither distinct worker count nor thread assignment
 * is fixed.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * 3 on main
 * 4 on main
 * 2 on main
 * 4 on main
 * 1 on ForkJoinPool.commonPool-worker-1
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream07ThreadNamesDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Capture the current thread inside the callback.
        values.parallelStream().forEach(n ->
                System.out.println(n + " on " + Thread.currentThread().getName()));
    }
}
