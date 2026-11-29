package com.example.example.parallelstrem;

import java.util.List;

/**
 * Real-world scenarios 82. Apply each product's independent discount and return new displayed
 * prices in input order.
 *
 * Walkthrough: Calculate discounted cents independently for each product. Collect new price labels
 * without changing products.
 *
 * Use case: Generate a discounted price catalog.
 * Interview point: Define rounding per line item. For general financial calculations choose exact
 * decimal arithmetic with an explicit rounding policy.
 *
 * Expected output (one possible run):
 * <pre>{@code
 * Input: [Product[name=Book, priceCents=2500, discountPercent=10], Product[name=Bag, priceCents=8000, discountPercent=15]]
 * Discounted prices (cents): [Book=2250, Bag=6800]
 * }</pre>
 * For this fixed input the reported values and their display order are deterministic.
 */
public class ParallelStream82ProductDiscountsDemo {

    public static void main(String[] args) {
        var values = List.of(new Product("Book", 2500, 10), new Product("Bag", 8000, 15));
        System.out.println("Input: " + values);

        // Calculate discounted cents independently for each product.
        var prices = values.parallelStream().map(product -> {
            long discountedCents = Math.round(product.priceCents() * (100L - product.discountPercent()) / 100.0);
            return product.name() + "=" + discountedCents;
        }).toList();
        System.out.println("Discounted prices (cents): " + prices);
    }

    private record Product(String name, long priceCents, int discountPercent) {}
}
