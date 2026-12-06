package com.feras.warehouse.validation;

import com.feras.warehouse.entity.Customer;
import com.feras.warehouse.entity.Order;
import com.feras.warehouse.entity.OrderItem;
import com.feras.warehouse.entity.Product;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for Jakarta Validation annotations on entities.
 */
class ValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Product validation - valid product passes")
    void testValidProduct() {
        Product product = new Product();
        product.setName("Valid Product");
        product.setPrice(new BigDecimal("29.99"));
        product.setStock(100);

        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Product validation - blank name fails")
    void testProductBlankName() {
        Product product = new Product();
        product.setName("");
        product.setPrice(new BigDecimal("29.99"));
        product.setStock(100);

        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("required")));
    }

    @Test
    @DisplayName("Product validation - null name fails")
    void testProductNullName() {
        Product product = new Product();
        product.setName(null);
        product.setPrice(new BigDecimal("29.99"));
        product.setStock(100);

        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    @DisplayName("Product validation - negative price fails")
    void testProductNegativePrice() {
        Product product = new Product();
        product.setName("Valid Product");
        product.setPrice(new BigDecimal("-10.00"));
        product.setStock(100);

        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("price")));
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("greater than zero")));
    }

    @Test
    @DisplayName("Product validation - zero price fails")
    void testProductZeroPrice() {
        Product product = new Product();
        product.setName("Valid Product");
        product.setPrice(new BigDecimal("0.00"));
        product.setStock(100);

        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("price")));
    }

    @Test
    @DisplayName("Product validation - negative stock fails")
    void testProductNegativeStock() {
        Product product = new Product();
        product.setName("Valid Product");
        product.setPrice(new BigDecimal("29.99"));
        product.setStock(-5);

        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("stock")));
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("greater than or equal to zero")));
    }

    @Test
    @DisplayName("Product validation - zero stock passes")
    void testProductZeroStock() {
        Product product = new Product();
        product.setName("Valid Product");
        product.setPrice(new BigDecimal("29.99"));
        product.setStock(0);

        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Customer validation - valid customer passes")
    void testValidCustomer() {
        Customer customer = new Customer();
        customer.setName("John Doe");
        customer.setEmail("john@example.com");

        Set<ConstraintViolation<Customer>> violations = validator.validate(customer);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Customer validation - blank name fails")
    void testCustomerBlankName() {
        Customer customer = new Customer();
        customer.setName("");
        customer.setEmail("john@example.com");

        Set<ConstraintViolation<Customer>> violations = validator.validate(customer);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    @DisplayName("Customer validation - invalid email fails")
    void testCustomerInvalidEmail() {
        Customer customer = new Customer();
        customer.setName("John Doe");
        customer.setEmail("not-an-email");

        Set<ConstraintViolation<Customer>> violations = validator.validate(customer);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
        assertTrue(violations.stream().anyMatch(v -> v.getMessage().contains("valid")));
    }

    @Test
    @DisplayName("Customer validation - blank email fails")
    void testCustomerBlankEmail() {
        Customer customer = new Customer();
        customer.setName("John Doe");
        customer.setEmail("");

        Set<ConstraintViolation<Customer>> violations = validator.validate(customer);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("email")));
    }

    @Test
    @DisplayName("Order validation - valid order passes")
    void testValidOrder() {
        Order order = new Order();
        order.setPriorityLevel(5);
        order.setOrderDate(LocalDate.now());

        Set<ConstraintViolation<Order>> violations = validator.validate(order);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Order validation - priority level 0 fails")
    void testOrderPriorityZero() {
        Order order = new Order();
        order.setPriorityLevel(0);
        order.setOrderDate(LocalDate.now());

        Set<ConstraintViolation<Order>> violations = validator.validate(order);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("priorityLevel")));
    }

    @Test
    @DisplayName("Order validation - priority level 11 fails")
    void testOrderPriorityEleven() {
        Order order = new Order();
        order.setPriorityLevel(11);
        order.setOrderDate(LocalDate.now());

        Set<ConstraintViolation<Order>> violations = validator.validate(order);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("priorityLevel")));
    }

    @Test
    @DisplayName("Order validation - priority level 1 passes")
    void testOrderPriorityOne() {
        Order order = new Order();
        order.setPriorityLevel(1);
        order.setOrderDate(LocalDate.now());

        Set<ConstraintViolation<Order>> violations = validator.validate(order);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Order validation - priority level 10 passes")
    void testOrderPriorityTen() {
        Order order = new Order();
        order.setPriorityLevel(10);
        order.setOrderDate(LocalDate.now());

        Set<ConstraintViolation<Order>> violations = validator.validate(order);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("OrderItem validation - valid item passes")
    void testValidOrderItem() {
        OrderItem item = new OrderItem();
        item.setQuantity(5);

        Set<ConstraintViolation<OrderItem>> violations = validator.validate(item);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("OrderItem validation - zero quantity fails")
    void testOrderItemZeroQuantity() {
        OrderItem item = new OrderItem();
        item.setQuantity(0);

        Set<ConstraintViolation<OrderItem>> violations = validator.validate(item);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("quantity")));
    }

    @Test
    @DisplayName("OrderItem validation - negative quantity fails")
    void testOrderItemNegativeQuantity() {
        OrderItem item = new OrderItem();
        item.setQuantity(-1);

        Set<ConstraintViolation<OrderItem>> violations = validator.validate(item);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("quantity")));
    }
}