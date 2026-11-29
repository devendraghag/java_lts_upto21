package com.example.example.parallelstrem;

import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Real-world scenarios 86. Filter a finite in-memory log snapshot, then aggregate errors by
 * service concurrently.
 *
 * Walkthrough: Filter a bounded snapshot to its error records. Count errors under each service
 * key.
 *
 * Use case: Count errors for an incident review.
 * Interview point: Streaming unbounded logs requires batching or other flow control. Avoid
 * collecting all live logs into memory.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: 20000 synthetic log entries
 * Errors per service: {api=2000, batch=2000}
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream86LogAnalysisDemo {

    public static void main(String[] args) {
        var values = IntStream.range(0, 20000)
                .mapToObj(i -> new LogEntry(i % 5 == 0 ? "ERROR" : "INFO", i % 2 == 0 ? "api" : "batch"))
                .toList();
        System.out.println("Input: " + values.size() + " synthetic log entries");

        // Filter a bounded snapshot to its error records.
        var errors = values.parallelStream().filter(entry -> entry.level().equals("ERROR"))
                .collect(Collectors.groupingByConcurrent(LogEntry::service, Collectors.counting()));
        System.out.println("Errors per service: " + new TreeMap<>(errors));
    }

    private record LogEntry(String level, String service) {}
}
