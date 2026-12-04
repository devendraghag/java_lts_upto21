package com.example.example.spliterator;
// JDK history: Spliterator was introduced in JDK 8.

import java.util.Arrays;
import java.util.Spliterator;

/**
 * Level 6: Repeat a split until each part can be processed directly.
 */
public class Spliterator06RecursiveSplitting {
    public static void main(String[] args) {
        visitParts(Arrays.asList(1, 2, 3, 4, 5, 6).spliterator());
    }

    static void visitParts(Spliterator<Integer> part) {
        if (part.estimateSize() > 2) {
            Spliterator<Integer> prefix = part.trySplit();
            if (prefix != null) {
                // Visiting the prefix first preserves the list's encounter order.
                visitParts(prefix);
                visitParts(part);
                return;
            }
        }
        System.out.print("Process one part:");
        part.forEachRemaining(n -> System.out.print(" " + n));
        System.out.println();
    }
}
