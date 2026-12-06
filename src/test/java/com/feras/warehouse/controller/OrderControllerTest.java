package com.feras.warehouse.controller;

import com.feras.warehouse.dto.OrderRequestDTO;
import com.feras.warehouse.entity.Order;
import com.feras.warehouse.service.OrderService;
import com.feras.warehouse.service.PriorityTreeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests for OrderController.
 * Uses WebMvcTest for controller layer testing.
 */
@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private PriorityTreeService priorityTreeService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createOrder_returnsCreatedOrder() throws Exception {
        Order order = new Order();
        order.setId(1L);
        order.setPriorityLevel(5);
        order.setOrderDate(LocalDate.now());

        when(orderService.createOrderFromRequest(any(OrderRequestDTO.class))).thenReturn(order);

        OrderRequestDTO request = new OrderRequestDTO();
        request.setCustomerId(1L);
        request.setPriorityLevel(5);

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.priorityLevel").value(5));

        verify(orderService).createOrderFromRequest(any(OrderRequestDTO.class));
    }

    @Test
    void createOrder_invalidPriority_returnsBadRequest() throws Exception {
        OrderRequestDTO request = new OrderRequestDTO();
        request.setCustomerId(1L);
        request.setPriorityLevel(15); // Invalid - must be 1-10

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(orderService, never()).createOrderFromRequest(any());
    }

    @Test
    void getAllOrders_returnsOrders() throws Exception {
        Order order = new Order();
        order.setId(1L);
        order.setPriorityLevel(5);
        order.setOrderDate(LocalDate.now());

        when(orderService.getAllOrders()).thenReturn(Arrays.asList(order));

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].priorityLevel").value(5));

        verify(orderService).getAllOrders();
    }

    @Test
    void getOrderById_returnsOrder() throws Exception {
        Order order = new Order();
        order.setId(1L);
        order.setPriorityLevel(5);
        order.setOrderDate(LocalDate.now());

        when(orderService.getOrderById(1L)).thenReturn(order);

        mockMvc.perform(get("/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.priorityLevel").value(5));

        verify(orderService).getOrderById(1L);
    }

    @Test
    void addOrderToPriorityTree_returnsOrder() throws Exception {
        Order order = new Order();
        order.setId(1L);
        order.setPriorityLevel(5);
        order.setOrderDate(LocalDate.now());

        when(priorityTreeService.addOrderToPriorityTree(1L)).thenReturn(order);

        mockMvc.perform(post("/orders/add-to-priority-tree")
                        .param("orderId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.priorityLevel").value(5));

        verify(priorityTreeService).addOrderToPriorityTree(1L);
    }

    @Test
    void getPriorityInorder_returnsSortedOrders() throws Exception {
        Order o1 = new Order();
        o1.setId(1L);
        o1.setPriorityLevel(3);
        o1.setOrderDate(LocalDate.now());

        Order o2 = new Order();
        o2.setId(2L);
        o2.setPriorityLevel(7);
        o2.setOrderDate(LocalDate.now());

        List<Order> sorted = Arrays.asList(o1, o2);
        when(priorityTreeService.getInorderTraversal()).thenReturn(sorted);

        mockMvc.perform(get("/orders/priority/inorder"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].priorityLevel").value(3))
                .andExpect(jsonPath("$[1].priorityLevel").value(7));

        verify(priorityTreeService).getInorderTraversal();
    }

    @Test
    void getHighestPriority_returnsOrder() throws Exception {
        Order order = new Order();
        order.setId(1L);
        order.setPriorityLevel(10);
        order.setOrderDate(LocalDate.now());

        when(priorityTreeService.getHighestPriority()).thenReturn(Optional.of(order));

        mockMvc.perform(get("/orders/priority/highest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.priorityLevel").value(10));

        verify(priorityTreeService).getHighestPriority();
    }

    @Test
    void getHighestPriority_emptyTree_returnsNotFound() throws Exception {
        when(priorityTreeService.getHighestPriority()).thenReturn(Optional.empty());

        mockMvc.perform(get("/orders/priority/highest"))
                .andExpect(status().isNotFound());

        verify(priorityTreeService).getHighestPriority();
    }

    @Test
    void getLowestPriority_returnsOrder() throws Exception {
        Order order = new Order();
        order.setId(1L);
        order.setPriorityLevel(1);
        order.setOrderDate(LocalDate.now());

        when(priorityTreeService.getLowestPriority()).thenReturn(Optional.of(order));

        mockMvc.perform(get("/orders/priority/lowest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.priorityLevel").value(1));

        verify(priorityTreeService).getLowestPriority();
    }

    @Test
    void getLowestPriority_emptyTree_returnsNotFound() throws Exception {
        when(priorityTreeService.getLowestPriority()).thenReturn(Optional.empty());

        mockMvc.perform(get("/orders/priority/lowest"))
                .andExpect(status().isNotFound());

        verify(priorityTreeService).getLowestPriority();
    }
}