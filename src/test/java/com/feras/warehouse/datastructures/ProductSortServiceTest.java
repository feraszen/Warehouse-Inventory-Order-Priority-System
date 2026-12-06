package com.feras.warehouse.datastructures;

import com.feras.warehouse.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for ProductSortService - Manual Insertion Sort implementation.
 * Tests cover sortByPrice, sortByStock, and descending variants.
 */
class ProductSortServiceTest {

    private ProductSortService sortService;

    @BeforeEach
    void setUp() {
        sortService = new ProductSortService();
    }

    private Product createProduct(Long id, String name, BigDecimal price, Integer stock) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setPrice(price);
        product.setStock(stock);
        return product;
    }

    @Test
    @DisplayName("sortByPrice - sorts products by price ascending")
    void testSortByPriceAscending() {
        List<Product> products = Arrays.asList(
                createProduct(1L, "Product C", new BigDecimal("30.00"), 10),
                createProduct(2L, "Product A", new BigDecimal("10.00"), 5),
                createProduct(3L, "Product B", new BigDecimal("20.00"), 15)
        );

        List<Product> sorted = sortService.sortByPrice(products);

        assertEquals(3, sorted.size());
        assertEquals(new BigDecimal("10.00"), sorted.get(0).getPrice());
        assertEquals(new BigDecimal("20.00"), sorted.get(1).getPrice());
        assertEquals(new BigDecimal("30.00"), sorted.get(2).getPrice());
        assertEquals("Product A", sorted.get(0).getName());
        assertEquals("Product B", sorted.get(1).getName());
        assertEquals("Product C", sorted.get(2).getName());
    }

    @Test
    @DisplayName("sortByPrice - handles duplicate prices (stable sort)")
    void testSortByPriceWithDuplicates() {
        List<Product> products = Arrays.asList(
                createProduct(1L, "Product A", new BigDecimal("20.00"), 10),
                createProduct(2L, "Product B", new BigDecimal("10.00"), 5),
                createProduct(3L, "Product C", new BigDecimal("20.00"), 15)
        );

        List<Product> sorted = sortService.sortByPrice(products);

        assertEquals(3, sorted.size());
        assertEquals(new BigDecimal("10.00"), sorted.get(0).getPrice());
        assertEquals(new BigDecimal("20.00"), sorted.get(1).getPrice());
        assertEquals(new BigDecimal("20.00"), sorted.get(2).getPrice());
        // Stable sort preserves relative order of equal elements
        assertEquals("Product A", sorted.get(1).getName());
        assertEquals("Product C", sorted.get(2).getName());
    }

    @Test
    @DisplayName("sortByPrice - empty list returns empty list")
    void testSortByPriceEmptyList() {
        List<Product> sorted = sortService.sortByPrice(List.of());
        assertTrue(sorted.isEmpty());
    }

    @Test
    @DisplayName("sortByPrice - null list returns empty list")
    void testSortByPriceNullList() {
        List<Product> sorted = sortService.sortByPrice(null);
        assertTrue(sorted.isEmpty());
    }

    @Test
    @DisplayName("sortByPrice - single element list")
    void testSortByPriceSingleElement() {
        Product product = createProduct(1L, "Single", new BigDecimal("15.00"), 5);
        List<Product> sorted = sortService.sortByPrice(List.of(product));
        assertEquals(1, sorted.size());
        assertEquals(product, sorted.get(0));
    }

    @Test
    @DisplayName("sortByPrice - already sorted list")
    void testSortByPriceAlreadySorted() {
        List<Product> products = Arrays.asList(
                createProduct(1L, "A", new BigDecimal("10.00"), 10),
                createProduct(2L, "B", new BigDecimal("20.00"), 5),
                createProduct(3L, "C", new BigDecimal("30.00"), 15)
        );

        List<Product> sorted = sortService.sortByPrice(products);

        assertEquals(3, sorted.size());
        assertEquals(new BigDecimal("10.00"), sorted.get(0).getPrice());
        assertEquals(new BigDecimal("20.00"), sorted.get(1).getPrice());
        assertEquals(new BigDecimal("30.00"), sorted.get(2).getPrice());
    }

    @Test
    @DisplayName("sortByPrice - reverse sorted list")
    void testSortByPriceReverseSorted() {
        List<Product> products = Arrays.asList(
                createProduct(1L, "C", new BigDecimal("30.00"), 10),
                createProduct(2L, "B", new BigDecimal("20.00"), 5),
                createProduct(3L, "A", new BigDecimal("10.00"), 15)
        );

        List<Product> sorted = sortService.sortByPrice(products);

        assertEquals(3, sorted.size());
        assertEquals(new BigDecimal("10.00"), sorted.get(0).getPrice());
        assertEquals(new BigDecimal("20.00"), sorted.get(1).getPrice());
        assertEquals(new BigDecimal("30.00"), sorted.get(2).getPrice());
    }

    @Test
    @DisplayName("sortByStock - sorts products by stock ascending")
    void testSortByStockAscending() {
        List<Product> products = Arrays.asList(
                createProduct(1L, "Product C", new BigDecimal("30.00"), 30),
                createProduct(2L, "Product A", new BigDecimal("10.00"), 5),
                createProduct(3L, "Product B", new BigDecimal("20.00"), 15)
        );

        List<Product> sorted = sortService.sortByStock(products);

        assertEquals(3, sorted.size());
        assertEquals(5, sorted.get(0).getStock());
        assertEquals(15, sorted.get(1).getStock());
        assertEquals(30, sorted.get(2).getStock());
        assertEquals("Product A", sorted.get(0).getName());
        assertEquals("Product B", sorted.get(1).getName());
        assertEquals("Product C", sorted.get(2).getName());
    }

    @Test
    @DisplayName("sortByStock - handles duplicate stock values (stable sort)")
    void testSortByStockWithDuplicates() {
        List<Product> products = Arrays.asList(
                createProduct(1L, "Product A", new BigDecimal("10.00"), 20),
                createProduct(2L, "Product B", new BigDecimal("20.00"), 10),
                createProduct(3L, "Product C", new BigDecimal("30.00"), 20)
        );

        List<Product> sorted = sortService.sortByStock(products);

        assertEquals(3, sorted.size());
        assertEquals(10, sorted.get(0).getStock());
        assertEquals(20, sorted.get(1).getStock());
        assertEquals(20, sorted.get(2).getStock());
        // Stable sort preserves relative order of equal elements
        assertEquals("Product A", sorted.get(1).getName());
        assertEquals("Product C", sorted.get(2).getName());
    }

    @Test
    @DisplayName("sortByStock - empty list returns empty list")
    void testSortByStockEmptyList() {
        List<Product> sorted = sortService.sortByStock(List.of());
        assertTrue(sorted.isEmpty());
    }

    @Test
    @DisplayName("sortByStock - null list returns empty list")
    void testSortByStockNullList() {
        List<Product> sorted = sortService.sortByStock(null);
        assertTrue(sorted.isEmpty());
    }

    @Test
    @DisplayName("sortByPriceDescending - sorts by price descending")
    void testSortByPriceDescending() {
        List<Product> products = Arrays.asList(
                createProduct(1L, "A", new BigDecimal("10.00"), 10),
                createProduct(2L, "B", new BigDecimal("20.00"), 5),
                createProduct(3L, "C", new BigDecimal("30.00"), 15)
        );

        List<Product> sorted = sortService.sortByPriceDescending(products);

        assertEquals(3, sorted.size());
        assertEquals(new BigDecimal("30.00"), sorted.get(0).getPrice());
        assertEquals(new BigDecimal("20.00"), sorted.get(1).getPrice());
        assertEquals(new BigDecimal("10.00"), sorted.get(2).getPrice());
    }

    @Test
    @DisplayName("sortByStockDescending - sorts by stock descending")
    void testSortByStockDescending() {
        List<Product> products = Arrays.asList(
                createProduct(1L, "A", new BigDecimal("10.00"), 5),
                createProduct(2L, "B", new BigDecimal("20.00"), 15),
                createProduct(3L, "C", new BigDecimal("30.00"), 10)
        );

        List<Product> sorted = sortService.sortByStockDescending(products);

        assertEquals(3, sorted.size());
        assertEquals(15, sorted.get(0).getStock());
        assertEquals(10, sorted.get(1).getStock());
        assertEquals(5, sorted.get(2).getStock());
    }

    @Test
    @DisplayName("Original list is not modified")
    void testOriginalListNotModified() {
        List<Product> original = Arrays.asList(
                createProduct(1L, "C", new BigDecimal("30.00"), 30),
                createProduct(2L, "A", new BigDecimal("10.00"), 5),
                createProduct(3L, "B", new BigDecimal("20.00"), 15)
        );

        List<Product> sorted = sortService.sortByPrice(original);

        // Original should remain unchanged
        assertEquals(new BigDecimal("30.00"), original.get(0).getPrice());
        assertEquals(new BigDecimal("10.00"), original.get(1).getPrice());
        assertEquals(new BigDecimal("20.00"), original.get(2).getPrice());
    }
}