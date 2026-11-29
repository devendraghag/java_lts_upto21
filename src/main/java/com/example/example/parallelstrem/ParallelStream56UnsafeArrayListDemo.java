package com.example.example.parallelstrem;

import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Expert 56. Compare concurrent writes to one preallocated ArrayList with a collector that
 * isolates mutable containers.
 *
 * Walkthrough: Compare one shared destination with isolated partial lists. Read sizes only after
 * each terminal operation returns.
 *
 * Use case: Diagnose missing items in a parallel export.
 * Interview point: Preallocation avoids deliberate resizing but provides no synchronization. A run
 * that happens to match is still unsafe.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 12000 integer IDs
 * Unsafe size: 12000
 * Collected size: 12000
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream56UnsafeArrayListDemo {

    public static void main(String[] args) {
        int count = 12000;
        System.out.println("Input: " + count + " integer IDs");

        // Compare one shared destination with isolated partial lists.
        // Deliberately unsafe: concurrent adds race on the same size field and backing array.
        var unsafe = new ArrayList<Integer>(count);
        IntStream.range(0, count).parallel().forEach(unsafe::add);
        var safe = IntStream.range(0, count).parallel().boxed().collect(Collectors.toList());
        System.out.println("Unsafe size: " + unsafe.size());
        System.out.println("Collected size: " + safe.size());
    }
}
