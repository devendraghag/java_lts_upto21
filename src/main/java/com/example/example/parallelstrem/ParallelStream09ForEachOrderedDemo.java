package com.example.example.parallelstrem;

import java.util.List;

/**
 * Easy 09. Compare free callback order with ordered delivery from the same list.
 *
 * Walkthrough: Print once with unconstrained delivery. Start a fresh pipeline for ordered
 * delivery.
 *
 * Use case: Write an ordered report after parallel calculations.
 * Interview point: Ordered actions follow encounter order. This coordination can reduce
 * throughput.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * forEach:
 * plum
 * fig
 * fig
 * pear
 * forEachOrdered:
 * pear
 * fig
 * plum
 * fig
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream09ForEachOrderedDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Print once with unconstrained delivery.
        System.out.println("forEach:");
        values.parallelStream().forEach(System.out::println);
        System.out.println("forEachOrdered:");
        values.parallelStream().forEachOrdered(System.out::println);
    }
}
