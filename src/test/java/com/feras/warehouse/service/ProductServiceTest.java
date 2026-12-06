package com.feras.warehouse.service;

import com.feras.warehouse.datastructures.ProductSortService;
import com.feras.warehouse.entity.Product;
import com.feras.warehouse.exception.ResourceNotFoundException;
import com.feras.warehouse.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests for ProductService.
 * Uses Mockito to mock the repository and sort service.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductSortService productSortService;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("Test Product");
        testProduct.setPrice(new BigDecimal("29.99"));
        testProduct.setStock(100);
    }

    @Test
    @DisplayName("createProduct - saves and returns product")
    void testCreateProduct() {
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        Product created = productService.createProduct(testProduct);

        assertNotNull(created);
        assertEquals("Test Product", created.getName());
        verify(productRepository).save(testProduct);
    }

    @Test
    @DisplayName("getAllProducts - returns all products from repository")
    void testGetAllProducts() {
        List<Product> products = Arrays.asList(testProduct);
        when(productRepository.findAll()).thenReturn(products);

        List<Product> result = productService.getAllProducts();

        assertEquals(1, result.size());
        verify(productRepository).findAll();
    }

    @Test
    @DisplayName("getProductById - returns product when found")
    void testGetProductByIdFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        Product found = productService.getProductById(1L);

        assertNotNull(found);
        assertEquals(1L, found.getId());
        verify(productRepository).findById(1L);
    }

    @Test
    @DisplayName("getProductById - throws ResourceNotFoundException when not found")
    void testGetProductByIdNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(999L));
        verify(productRepository).findById(999L);
    }

    @Test
    @DisplayName("updateProduct - updates and returns product")
    void testUpdateProduct() {
        Product updatedDetails = new Product();
        updatedDetails.setName("Updated Product");
        updatedDetails.setPrice(new BigDecimal("39.99"));
        updatedDetails.setStock(50);

        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product updated = productService.updateProduct(1L, updatedDetails);

        assertEquals("Updated Product", updated.getName());
        assertEquals(new BigDecimal("39.99"), updated.getPrice());
        assertEquals(50, updated.getStock());
        verify(productRepository).findById(1L);
        verify(productRepository).save(testProduct);
    }

    @Test
    @DisplayName("updateProduct - throws exception when product not found")
    void testUpdateProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.updateProduct(999L, testProduct));
    }

    @Test
    @DisplayName("deleteProduct - deletes product when found")
    void testDeleteProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        productService.deleteProduct(1L);

        verify(productRepository).findById(1L);
        verify(productRepository).delete(testProduct);
    }

    @Test
    @DisplayName("deleteProduct - throws exception when product not found")
    void testDeleteProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.deleteProduct(999L));
    }

    @Test
    @DisplayName("getProductsSortedByPrice - delegates to sort service")
    void testGetProductsSortedByPrice() {
        List<Product> products = Arrays.asList(testProduct);
        when(productRepository.findAll()).thenReturn(products);
        when(productSortService.sortByPrice(products)).thenReturn(products);

        List<Product> result = productService.getProductsSortedByPrice();

        assertEquals(1, result.size());
        verify(productRepository).findAll();
        verify(productSortService).sortByPrice(products);
    }

    @Test
    @DisplayName("getProductsSortedByStock - delegates to sort service")
    void testGetProductsSortedByStock() {
        List<Product> products = Arrays.asList(testProduct);
        when(productRepository.findAll()).thenReturn(products);
        when(productSortService.sortByStock(products)).thenReturn(products);

        List<Product> result = productService.getProductsSortedByStock();

        assertEquals(1, result.size());
        verify(productRepository).findAll();
        verify(productSortService).sortByStock(products);
    }
}