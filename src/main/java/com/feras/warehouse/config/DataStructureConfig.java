package com.feras.warehouse.config;

import com.feras.warehouse.datastructures.OrderBST;
import com.feras.warehouse.datastructures.ProductSortService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class to register data structure beans.
 */
@Configuration
public class DataStructureConfig {

    @Bean
    public OrderBST orderBST() {
        return new OrderBST();
    }

    @Bean
    public ProductSortService productSortService() {
        return new ProductSortService();
    }
}