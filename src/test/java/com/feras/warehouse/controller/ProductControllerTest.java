package com.feras.warehouse.controller;

import com.feras.warehouse.entity.Product;
import com.feras.warehouse.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests for ProductController.
 * Uses WebMvcTest for controller layer testing.
 */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllProducts_returnsProducts() throws Exception {
        Product product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setPrice(new BigDecimal("29.99"));
        product.setStock(100);

        when(productService.getAllProducts()).thenReturn(Arrays.asList(product));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Test Product"))
                .andExpect(jsonPath("$[0].price").value(29.99))
                .andExpect(jsonPath("$[0].stock").value(100));

        verify(productService).getAllProducts();
    }

    @Test
    void getProductById_returnsProduct() throws Exception {
        Product product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setPrice(new BigDecimal("29.99"));
        product.setStock(100);

        when(productService.getProductById(1L)).thenReturn(product);

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Product"));

        verify(productService).getProductById(1L);
    }

    @Test
    void createProduct_returnsCreatedProduct() throws Exception {
        Product product = new Product();
        product.setId(1L);
        product.setName("New Product");
        product.setPrice(new BigDecimal("39.99"));
        product.setStock(50);

        when(productService.createProduct(any(Product.class))).thenReturn(product);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("New Product"));

        verify(productService).createProduct(any(Product.class));
    }

    @Test
    void createProduct_invalidData_returnsBadRequest() throws Exception {
        Product product = new Product();
        product.setName(""); // Invalid - blank name
        product.setPrice(new BigDecimal("-10.00")); // Invalid - negative price
        product.setStock(-5); // Invalid - negative stock

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isBadRequest());

        verify(productService, never()).createProduct(any());
    }

    @Test
    void updateProduct_returnsUpdatedProduct() throws Exception {
        Product product = new Product();
        product.setId(1L);
        product.setName("Updated Product");
        product.setPrice(new BigDecimal("49.99"));
        product.setStock(75);

        when(productService.updateProduct(eq(1L), any(Product.class))).thenReturn(product);

        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Product"));

        verify(productService).updateProduct(eq(1L), any(Product.class));
    }

    @Test
    void deleteProduct_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isNoContent());

        verify(productService).deleteProduct(1L);
    }

    @Test
    void getProductsSortedByPrice_returnsSortedProducts() throws Exception {
        Product p1 = new Product();
        p1.setId(1L);
        p1.setName("A");
        p1.setPrice(new BigDecimal("10.00"));
        p1.setStock(10);

        Product p2 = new Product();
        p2.setId(2L);
        p2.setName("B");
        p2.setPrice(new BigDecimal("20.00"));
        p2.setStock(20);

        List<Product> sorted = Arrays.asList(p1, p2);
        when(productService.getProductsSortedByPrice()).thenReturn(sorted);

        mockMvc.perform(get("/products/sorted").param("by", "price"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("A"))
                .andExpect(jsonPath("$[1].name").value("B"));

        verify(productService).getProductsSortedByPrice();
    }

    @Test
    void getProductsSortedByStock_returnsSortedProducts() throws Exception {
        Product p1 = new Product();
        p1.setId(1L);
        p1.setName("A");
        p1.setPrice(new BigDecimal("10.00"));
        p1.setStock(5);

        Product p2 = new Product();
        p2.setId(2L);
        p2.setName("B");
        p2.setPrice(new BigDecimal("20.00"));
        p2.setStock(15);

        List<Product> sorted = Arrays.asList(p1, p2);
        when(productService.getProductsSortedByStock()).thenReturn(sorted);

        mockMvc.perform(get("/products/sorted").param("by", "stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("A"))
                .andExpect(jsonPath("$[1].name").value("B"));

        verify(productService).getProductsSortedByStock();
    }

    @Test
    void getProductsSorted_invalidParameter_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/products/sorted").param("by", "invalid"))
                .andExpect(status().isBadRequest());
    }
}