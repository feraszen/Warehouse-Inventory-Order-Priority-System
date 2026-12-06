package com.feras.warehouse.controller;

import com.feras.warehouse.dto.OrderRequestDTO;
import com.feras.warehouse.entity.Customer;
import com.feras.warehouse.entity.Order;
import com.feras.warehouse.service.OrderService;
import com.feras.warehouse.service.PriorityTreeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final PriorityTreeService priorityTreeService;

    @PostMapping
    public ResponseEntity<Order> createOrder(
            @Valid @RequestBody OrderRequestDTO request) {

        Order order = new Order();

        order.setPriorityLevel(request.getPriorityLevel());

        Customer customer = new Customer();
        customer.setId(request.getCustomerId());

        order.setCustomer(customer);

        Order created = orderService.createOrder(order);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @PostMapping("/add-to-priority-tree")
    public ResponseEntity<Order> addOrderToPriorityTree(
            @RequestParam Long orderId) {

        Order order = priorityTreeService.addOrderToPriorityTree(orderId);

        return ResponseEntity.ok(order);
    }

    @GetMapping("/priority/inorder")
    public ResponseEntity<List<Order>> getPriorityInorder() {
        return ResponseEntity.ok(priorityTreeService.getInorderTraversal());
    }

    @GetMapping("/priority/highest")
    public ResponseEntity<Order> getHighestPriority() {

        Optional<Order> highest =
                priorityTreeService.getHighestPriority();

        return highest
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/priority/lowest")
    public ResponseEntity<Order> getLowestPriority() {

        Optional<Order> lowest =
                priorityTreeService.getLowestPriority();

        return lowest
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
