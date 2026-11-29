package com.example.example.parallelstrem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Expert 62. Protect shared appends with one lock and compare append order with an ordered
 * collector.
 *
 * Walkthrough: Serialize appends using the wrapper's lock. Compare arrival order with the
 * collected list.
 *
 * Use case: Understand contention when adapting older collection-based code.
 * Interview point: Mutations serialize on the list lock. Locking makes individual adds safe
 * without preserving encounter order.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Synchronized appends: [3, 4, 2, 4, 1]
 * Ordered collection: [4, 1, 3, 2, 4]
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream62SynchronizedListDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Serialize appends using the wrapper's lock.
        List<Integer> shared = Collections.synchronizedList(new ArrayList<>());
        values.parallelStream().forEach(shared::add);
        System.out.println("Synchronized appends: " + shared);
        System.out.println("Ordered collection: " + values.parallelStream().toList());
    }
}
