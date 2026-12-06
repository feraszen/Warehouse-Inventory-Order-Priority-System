package com.feras.warehouse.service;

import com.feras.warehouse.datastructures.ProductSortService;
import com.feras.warehouse.entity.Product;
import com.feras.warehouse.exception.ResourceNotFoundException;
import com.feras.warehouse.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductSortService productSortService;

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    public Product updateProduct(Long id, Product productDetails) {
        Product product = getProductById(id);
        product.setName(productDetails.getName());
        product.setPrice(productDetails.getPrice());
        product.setStock(productDetails.getStock());
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }

    public List<Product> getProductsSortedByPrice() {
        List<Product> products = productRepository.findAll();
        return productSortService.sortByPrice(products);
    }

    public List<Product> getProductsSortedByStock() {
        List<Product> products = productRepository.findAll();
        return productSortService.sortByStock(products);
    }
}