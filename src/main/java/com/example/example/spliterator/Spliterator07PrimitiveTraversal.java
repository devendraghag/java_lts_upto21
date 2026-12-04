package com.example.example.spliterator;
// JDK history: Spliterator was introduced in JDK 8.

import java.util.Arrays;
import java.util.Spliterator;
import java.util.function.IntConsumer;

/**
 * Level 7: Visit an int array using the primitive specialization OfInt.
 */
public class Spliterator07PrimitiveTraversal {
    public static void main(String[] args) {
        Spliterator.OfInt scores = Arrays.spliterator(new int[] {70, 80, 90});
        // IntConsumer selects the overload that receives each score as an int.
        IntConsumer showScore = score -> System.out.println("Score: " + score);
        scores.forEachRemaining(showScore);
    }
}
