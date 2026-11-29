package com.example.example.parallelstrem;

import java.util.List;

/**
 * Easy 08. Apply a terminal action independently to each even input.
 *
 * Walkthrough: Retain only even inputs. Run the terminal action for each retained value.
 *
 * Use case: Emit independent diagnostic events.
 * Interview point: forEach does not serialize callbacks. Avoid unsynchronized shared writes.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Accepted: 4
 * Accepted: 2
 * Accepted: 4
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream08ForEachDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Retain only even inputs.
        values.parallelStream()
                .filter(n -> n % 2 == 0)
                .forEach(n -> System.out.println("Accepted: " + n));
    }
}
