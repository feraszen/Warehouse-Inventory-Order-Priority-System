package com.feras.warehouse.service;

import com.feras.warehouse.entity.Customer;
import com.feras.warehouse.entity.Order;
import com.feras.warehouse.entity.OrderItem;
import com.feras.warehouse.entity.Product;
import com.feras.warehouse.exception.ResourceNotFoundException;
import com.feras.warehouse.repository.CustomerRepository;
import com.feras.warehouse.repository.OrderItemRepository;
import com.feras.warehouse.repository.OrderRepository;
import com.feras.warehouse.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests for OrderService.
 * Uses Mockito to mock repositories.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @InjectMocks
    private OrderService orderService;

    private Customer testCustomer;
    private Product testProduct;
    private Order testOrder;
    private OrderItem testOrderItem;

    @BeforeEach
    void setUp() {
        testCustomer = new Customer();
        testCustomer.setId(1L);
        testCustomer.setName("John Doe");
        testCustomer.setEmail("john@example.com");

        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("Test Product");
        testProduct.setPrice(new java.math.BigDecimal("29.99"));
        testProduct.setStock(100);

        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setPriorityLevel(5);
        testOrder.setOrderDate(LocalDate.now());
        testOrder.setCustomer(testCustomer);

        testOrderItem = new OrderItem();
        testOrderItem.setId(1L);
        testOrderItem.setQuantity(2);
        testOrderItem.setProduct(testProduct);
        testOrderItem.setOrder(testOrder);
    }

    @Test
    @DisplayName("createOrder - creates order with valid customer and items")
    void testCreateOrder() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order order = new Order();
        order.setPriorityLevel(5);
        order.setCustomer(testCustomer);
        order.setOrderItems(List.of(testOrderItem));

        Order created = orderService.createOrder(order);

        assertNotNull(created);
        assertEquals(5, created.getPriorityLevel());
        assertEquals(testCustomer, created.getCustomer());
        assertEquals(1, created.getOrderItems().size());
        verify(customerRepository).findById(1L);
        verify(productRepository).findById(1L);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    @DisplayName("createOrder - throws exception when customer not found")
    void testCreateOrderCustomerNotFound() {
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        Order order = new Order();
        order.setPriorityLevel(5);
        order.setCustomer(testCustomer);
        order.getCustomer().setId(999L);

        assertThrows(ResourceNotFoundException.class, () -> orderService.createOrder(order));
        verify(customerRepository).findById(999L);
    }

    @Test
    @DisplayName("createOrder - throws exception when product not found")
    void testCreateOrderProductNotFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(testCustomer));
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        Order order = new Order();
        order.setPriorityLevel(5);
        order.setCustomer(testCustomer);
        OrderItem item = new OrderItem();
        item.setProduct(testProduct);
        item.getProduct().setId(999L);
        order.setOrderItems(List.of(item));

        assertThrows(ResourceNotFoundException.class, () -> orderService.createOrder(order));
    }

    @Test
    @DisplayName("getAllOrders - returns all orders")
    void testGetAllOrders() {
        List<Order> orders = Arrays.asList(testOrder);
        when(orderRepository.findAll()).thenReturn(orders);

        List<Order> result = orderService.getAllOrders();

        assertEquals(1, result.size());
        verify(orderRepository).findAll();
    }

    @Test
    @DisplayName("getOrderById - returns order when found")
    void testGetOrderByIdFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        Order found = orderService.getOrderById(1L);

        assertNotNull(found);
        assertEquals(1L, found.getId());
        verify(orderRepository).findById(1L);
    }

    @Test
    @DisplayName("getOrderById - throws exception when not found")
    void testGetOrderByIdNotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrderById(999L));
        verify(orderRepository).findById(999L);
    }

    @Test
    @DisplayName("deleteOrder - deletes order when found")
    void testDeleteOrder() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        orderService.deleteOrder(1L);

        verify(orderRepository).findById(1L);
        verify(orderRepository).delete(testOrder);
    }

    @Test
    @DisplayName("deleteOrder - throws exception when not found")
    void testDeleteOrderNotFound() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.deleteOrder(999L));
    }
}