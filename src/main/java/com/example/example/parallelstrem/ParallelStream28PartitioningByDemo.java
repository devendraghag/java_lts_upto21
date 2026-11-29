package com.example.example.parallelstrem;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Intermediate 28. Use one parallel pass to form two groups with a boolean classifier.
 *
 * Walkthrough: Classify every number with a boolean predicate. Read both sides of the partition.
 *
 * Use case: Split records into passing and failing validation groups.
 * Interview point: partitioningBy supplies both boolean keys even when one partition is empty.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [4, 1, 3, 2, 4]
 * Below three: [1, 2]
 * Three or more: [4, 3, 4]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream28PartitioningByDemo {

    public static void main(String[] args) {
        List<Integer> values = List.of(4, 1, 3, 2, 4);
        System.out.println("Input: " + values);

        // Classify every number with a boolean predicate.
        var groups = values.parallelStream().collect(Collectors.partitioningBy(n -> n >= 3));
        System.out.println("Below three: " + groups.get(false));
        System.out.println("Three or more: " + groups.get(true));
    }
}
