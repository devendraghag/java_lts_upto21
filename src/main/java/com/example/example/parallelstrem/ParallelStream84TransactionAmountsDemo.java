package com.example.example.parallelstrem;

import java.math.BigDecimal;
import java.util.List;

/**
 * Real-world scenarios 84. Sum signed decimal transaction amounts without rounding partial totals.
 *
 * Walkthrough: Represent each signed amount exactly in decimal. Add all partial balances without
 * intermediate rounding.
 *
 * Use case: Reconcile charges and refunds in one currency.
 * Interview point: Parse monetary amounts from decimal text. Rounding at each combine step can
 * break associativity.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [100.25, -12.10, 4.85]
 * Net transactions: 93.00
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream84TransactionAmountsDemo {

    public static void main(String[] args) {
        var values = List.of(new BigDecimal("100.25"), new BigDecimal("-12.10"), new BigDecimal("4.85"));
        System.out.println("Input: " + values);

        // Represent each signed amount exactly in decimal.
        var balance = values.parallelStream().reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("Net transactions: " + balance.toPlainString());
    }
}
