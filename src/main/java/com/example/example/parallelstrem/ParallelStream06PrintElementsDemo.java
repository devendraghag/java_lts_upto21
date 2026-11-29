package com.example.example.parallelstrem;

import java.util.List;

/**
 * Easy 06. Print each input from the task that visits it. The same word appears twice because the
 * source contains it twice.
 *
 * Walkthrough: Start from the list of words. Send each visited word to the console.
 *
 * Use case: Trace which records a small batch visits.
 * Interview point: Line order may vary. Console I/O can dominate the cost of the work.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * plum
 * fig
 * fig
 * pear
 * }</pre>
 * Scheduling, environment, selected elements or measurements can vary as described above.
 */
public class ParallelStream06PrintElementsDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Start from the list of words.
        values.parallelStream().forEach(System.out::println);
    }
}
