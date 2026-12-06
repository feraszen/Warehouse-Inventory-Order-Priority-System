package com.feras.warehouse.service;

import com.feras.warehouse.dto.OrderRequestDTO;
import com.feras.warehouse.entity.Customer;
import com.feras.warehouse.entity.Order;
import com.feras.warehouse.entity.OrderItem;
import com.feras.warehouse.entity.Product;
import com.feras.warehouse.exception.ResourceNotFoundException;
import com.feras.warehouse.repository.CustomerRepository;
import com.feras.warehouse.repository.OrderItemRepository;
import com.feras.warehouse.repository.OrderRepository;
import com.feras.warehouse.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;

    public Order createOrderFromRequest(OrderRequestDTO request) {
        Order order = new Order();
        order.setPriorityLevel(request.getPriorityLevel());
        Customer customer = new Customer();
        customer.setId(request.getCustomerId());
        order.setCustomer(customer);
        for (var requestedItem : request.getOrderItems()) {
            OrderItem item = new OrderItem();
            Product product = new Product();
            product.setId(requestedItem.getProductId());
            item.setProduct(product);
            item.setQuantity(requestedItem.getQuantity());
            order.addOrderItem(item);
        }
        return createOrder(order);
    }

    public Order createOrder(Order order) {

        if (order.getCustomer() == null || order.getCustomer().getId() == null) {
            throw new IllegalArgumentException("Customer ID is required");
        }

        Customer customer = customerRepository.findById(order.getCustomer().getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + order.getCustomer().getId()));

        order.setCustomer(customer);

        if (order.getOrderDate() == null) {
            order.setOrderDate(LocalDate.now());
        }

        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {

            for (OrderItem item : order.getOrderItems()) {

                if (item.getProduct() == null || item.getProduct().getId() == null) {
                    throw new IllegalArgumentException("Product ID is required");
                }

                Product product = productRepository.findById(item.getProduct().getId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Product not found with id: " + item.getProduct().getId()));

                item.setProduct(product);
                item.setOrder(order);
            }
        }

        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found with id: " + id));
    }

    public void deleteOrder(Long id) {
        Order order = getOrderById(id);
        orderRepository.delete(order);
    }
}
