package com.example.example.spliterator;
// JDK history: Spliterator was introduced in JDK 8.

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Spliterator;

/**
 * Level 5: Read the guarantees a source gives its caller.
 */
public class Spliterator05Characteristics {
    public static void main(String[] args) {
        ArrayList<String> list = new ArrayList<>();
        list.add("tea");
        list.add("tea");
        describe("ArrayList", list.spliterator());
        describe("HashSet", new HashSet<>(list).spliterator());
    }

    static void describe(String source, Spliterator<String> items) {
        System.out.println(source);
        // ORDERED promises an encounter order. DISTINCT rules out equal elements.
        System.out.println("  Ordered: " + items.hasCharacteristics(Spliterator.ORDERED));
        System.out.println("  Distinct: " + items.hasCharacteristics(Spliterator.DISTINCT));
        // getExactSizeIfKnown returns -1 when the source does not report SIZED.
        System.out.println("  Exact size: " + items.getExactSizeIfKnown());
    }
}
