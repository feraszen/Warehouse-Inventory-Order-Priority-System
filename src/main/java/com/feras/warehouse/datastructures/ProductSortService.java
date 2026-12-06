package com.feras.warehouse.datastructures;

import com.feras.warehouse.entity.Product;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Manual sorting implementation for Product entities.
 *
 * Algorithm: Insertion Sort
 * - Time Complexity: O(n^2) worst/average case, O(n) best case (already sorted)
 * - Total additional space: O(n) for the defensive list copy
 * - Sorting loop alone: O(1) auxiliary space on the working copy
 * - Stable sort: maintains relative order of equal elements
 *
 * NO built-in sorting methods used (Collections.sort, Arrays.sort, Stream.sorted, etc.)
 * All comparisons and shifting done manually.
 */
public class ProductSortService {

    /**
     * Sorts products by price in ascending order using Insertion Sort.
     *
     * @param products list of products to sort (creates a new list, doesn't modify original)
     * @return new list of products sorted by price (lowest to highest)
     */
    public List<Product> sortByPrice(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return new ArrayList<>();
        }

        // Create a copy to avoid modifying the original list
        List<Product> sorted = new ArrayList<>(products);

        // Insertion Sort: iterate through each element starting from the second
        for (int i = 1; i < sorted.size(); i++) {
            Product current = sorted.get(i);
            BigDecimal currentPrice = current.getPrice();
            int j = i - 1;

            // Shift elements greater than currentPrice one position to the right
            // Manual comparison using BigDecimal.compareTo()
            while (j >= 0 && sorted.get(j).getPrice().compareTo(currentPrice) > 0) {
                // Manual shifting: move element at j to j+1
                sorted.set(j + 1, sorted.get(j));
                j--;
            }

            // Insert the current element at the correct position
            sorted.set(j + 1, current);
        }

        return sorted;
    }

    /**
     * Sorts products by stock in ascending order using Insertion Sort.
     *
     * @param products list of products to sort (creates a new list, doesn't modify original)
     * @return new list of products sorted by stock (lowest to highest)
     */
    public List<Product> sortByStock(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return new ArrayList<>();
        }

        // Create a copy to avoid modifying the original list
        List<Product> sorted = new ArrayList<>(products);

        // Insertion Sort: iterate through each element starting from the second
        for (int i = 1; i < sorted.size(); i++) {
            Product current = sorted.get(i);
            Integer currentStock = current.getStock();
            int j = i - 1;

            // Shift elements greater than currentStock one position to the right
            // Manual comparison using Integer.compareTo()
            while (j >= 0 && sorted.get(j).getStock().compareTo(currentStock) > 0) {
                // Manual shifting: move element at j to j+1
                sorted.set(j + 1, sorted.get(j));
                j--;
            }

            // Insert the current element at the correct position
            sorted.set(j + 1, current);
        }

        return sorted;
    }

    /**
     * Sorts products by price in descending order using Insertion Sort.
     *
     * @param products list of products to sort
     * @return new list of products sorted by price (highest to lowest)
     */
    public List<Product> sortByPriceDescending(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return new ArrayList<>();
        }

        List<Product> sorted = new ArrayList<>(products);

        for (int i = 1; i < sorted.size(); i++) {
            Product current = sorted.get(i);
            BigDecimal currentPrice = current.getPrice();
            int j = i - 1;

            // Shift elements less than currentPrice one position to the right (for descending)
            while (j >= 0 && sorted.get(j).getPrice().compareTo(currentPrice) < 0) {
                sorted.set(j + 1, sorted.get(j));
                j--;
            }

            sorted.set(j + 1, current);
        }

        return sorted;
    }

    /**
     * Sorts products by stock in descending order using Insertion Sort.
     *
     * @param products list of products to sort
     * @return new list of products sorted by stock (highest to lowest)
     */
    public List<Product> sortByStockDescending(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return new ArrayList<>();
        }

        List<Product> sorted = new ArrayList<>(products);

        for (int i = 1; i < sorted.size(); i++) {
            Product current = sorted.get(i);
            Integer currentStock = current.getStock();
            int j = i - 1;

            // Shift elements less than currentStock one position to the right (for descending)
            while (j >= 0 && sorted.get(j).getStock().compareTo(currentStock) < 0) {
                sorted.set(j + 1, sorted.get(j));
                j--;
            }

            sorted.set(j + 1, current);
        }

        return sorted;
    }
}