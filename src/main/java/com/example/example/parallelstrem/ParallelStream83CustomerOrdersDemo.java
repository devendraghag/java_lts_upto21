package com.example.example.parallelstrem;

import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Real-world scenarios 83. Calculate each line's value, then merge partial totals by customer.
 *
 * Walkthrough: Calculate each order line's extended price. Group and sum line values by customer.
 *
 * Use case: Generate customer billing summaries.
 * Interview point: Use the same currency for all amounts in a group. Widen multiplication before
 * summing large totals.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [Order[customer=Asha, quantity=2, unitCents=350], Order[customer=Ben, quantity=1, unitCents=900], Order[customer=Asha, quantity=3, unitCents=100]]
 * Order totals per customer (cents): {Asha=1000, Ben=900}
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream83CustomerOrdersDemo {

    public static void main(String[] args) {
        var values = List.of(new Order("Asha", 2, 350), new Order("Ben", 1, 900),
                new Order("Asha", 3, 100));
        System.out.println("Input: " + values);

        // Calculate each order line's extended price.
        var totals = values.parallelStream().collect(Collectors.groupingBy(Order::customer,
                TreeMap::new, Collectors.summingLong(order -> order.quantity() * order.unitCents())));
        System.out.println("Order totals per customer (cents): " + totals);
    }

    private record Order(String customer, int quantity, long unitCents) {}
}
