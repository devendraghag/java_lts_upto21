package com.example.example.parallelstrem;

import java.util.Objects;
import java.util.Spliterator;
import java.util.function.IntConsumer;
import java.util.stream.StreamSupport;

/**
 * Advanced 55. Implement a half-open integer range that hands a prefix to each split and retains
 * the suffix.
 *
 * Walkthrough: Give each split a prefix and retain its suffix. Use the primitive cursor in a
 * parallel square transformation.
 * <pre>{@code
 * source -> spliterator -> prefix + remaining suffix -> element visits
 * }</pre>
 *
 * Use case: Expose a partitionable generated sequence without building a list.
 * Interview point: Each child owns a disjoint range. Report exact sizes only when every child can
 * uphold them.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: range [0, 8)
 * Squares: [0, 1, 4, 9, 16, 25, 36, 49]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream55CustomSpliteratorDemo {

    public static void main(String[] args) {
        int end = 8;
        System.out.println("Input: " + "range [0, " + end + ")");

        // Give each split a prefix and retain its suffix.
        var squares = StreamSupport.intStream(new Range(0, end), true)
                .map(n -> n * n).boxed().toList();
        System.out.println("Squares: " + squares);
    }

    private static final class Range implements Spliterator.OfInt {
        private int next;
        private final int end;
        Range(int start, int end) { this.next = start; this.end = end; }

        @Override public boolean tryAdvance(IntConsumer action) {
            Objects.requireNonNull(action);
            if (next >= end) return false;
            action.accept(next++);
            return true;
        }

        @Override public OfInt trySplit() {
            int middle = next + (end - next) / 2;
            if (middle == next) return null;
            var prefix = new Range(next, middle);
            next = middle;
            return prefix;
        }

        @Override public long estimateSize() { return (long) end - next; }
        @Override public int characteristics() { return ORDERED | SIZED | SUBSIZED | NONNULL | IMMUTABLE; }
    }
}
