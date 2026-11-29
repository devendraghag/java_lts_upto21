package com.example.example.parallelstrem;

import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

/**
 * Expert 58. Compare a compound read-modify-write sequence with one atomic per-key update.
 *
 * Walkthrough: Read and write a map key in separate operations. Repeat with one atomic merge per
 * event.
 *
 * Use case: Update concurrent counts for recurring event keys.
 * Interview point: A thread-safe map makes individual calls safe. Competing tasks can still read
 * the same old value. Lost updates are possible on any parallel run.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 1000 events for one key
 * Separate get/put: 1000
 * Atomic merge: 1000
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream58CheckThenActRaceDemo {

    public static void main(String[] args) {
        int attempts = 1000;
        System.out.println("Input: " + attempts + " events for one key");

        // Read and write a map key in separate operations.
        var unsafe = new ConcurrentHashMap<String, Integer>();
        IntStream.range(0, attempts).parallel().forEach(n -> {
            int before = unsafe.getOrDefault("orders", 0);
            unsafe.put("orders", before + 1);
        });
        var safe = new ConcurrentHashMap<String, Integer>();
        IntStream.range(0, attempts).parallel().forEach(n -> safe.merge("orders", 1, Integer::sum));
        System.out.println("Separate get/put: " + unsafe.get("orders"));
        System.out.println("Atomic merge: " + safe.get("orders"));
    }
}
