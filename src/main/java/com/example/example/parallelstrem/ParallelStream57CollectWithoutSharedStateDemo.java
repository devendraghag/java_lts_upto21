package com.example.example.parallelstrem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Expert 57. Supply fresh partial lists and merge them once workers finish their local additions.
 *
 * Walkthrough: Allocate a new list for each collector partition. Merge completed lists using
 * addAll.
 *
 * Use case: Build an editable output list from independent transformations.
 * Interview point: Returning the same list from the supplier defeats partition isolation.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [pear, fig, plum, fig]
 * Collected: [PEAR, FIG, PLUM, FIG]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream57CollectWithoutSharedStateDemo {

    public static void main(String[] args) {
        List<String> values = List.of("pear", "fig", "plum", "fig");
        System.out.println("Input: " + values);

        // Allocate a new list for each collector partition.
        var labels = values.parallelStream()
                .map(s -> s.toUpperCase(Locale.ROOT))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
        System.out.println("Collected: " + labels);
    }
}
