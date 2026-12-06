package com.feras.warehouse.service;

import com.feras.warehouse.datastructures.OrderBST;
import com.feras.warehouse.datastructures.OrderNode;
import com.feras.warehouse.entity.Order;
import com.feras.warehouse.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class PriorityTreeService {

    private final OrderRepository orderRepository;
    private final OrderBST orderBST;

    /**
     * Adds an order to the priority BST.
     *
     * @param orderId the ID of the order to add
     * @return the order that was added
     */
    public Order addOrderToPriorityTree(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with id: " + orderId));

        orderBST.insert(order);
        return order;
    }

    /**
     * Adds multiple orders to the priority BST.
     *
     * @param orderIds list of order IDs to add
     * @return list of orders that were added
     */
    public List<Order> addOrdersToPriorityTree(List<Long> orderIds) {
        return orderIds.stream()
                .map(this::addOrderToPriorityTree)
                .toList();
    }

    /**
     * Gets all orders in the priority tree in sorted order (inorder traversal).
     * Returns orders from lowest priority to highest priority.
     *
     * @return list of orders sorted by priority
     */
    public List<Order> getInorderTraversal() {
        return orderBST.inorder();
    }

    /**
     * Gets the order with the highest priority.
     *
     * @return Optional containing the highest priority order
     */
    public Optional<Order> getHighestPriority() {
        return orderBST.findHighest();
    }

    /**
     * Gets the order with the lowest priority.
     *
     * @return Optional containing the lowest priority order
     */
    public Optional<Order> getLowestPriority() {
        return orderBST.findLowest();
    }

    /**
     * Searches for an order with a specific priority level.
     *
     * @param priorityLevel the priority level to search for (1-10)
     * @return Optional containing the order if found
     */
    public Optional<Order> searchByPriority(int priorityLevel) {
        if (priorityLevel < 1 || priorityLevel > 10) {
            throw new IllegalArgumentException("Priority level must be between 1 and 10");
        }
        return orderBST.search(priorityLevel);
    }

    /**
     * Gets the number of orders in the priority tree.
     *
     * @return count of orders in the tree
     */
    public int getTreeSize() {
        return orderBST.size();
    }

    /**
     * Checks if the priority tree is empty.
     *
     * @return true if empty, false otherwise
     */
    public boolean isTreeEmpty() {
        return orderBST.isEmpty();
    }

    /**
     * Clears the priority tree.
     */
    public void clearTree() {
        orderBST.clear();
    }

    /**
     * Loads all orders from the database into the priority tree.
     * Useful for initializing the tree on application startup.
     *
     * @return number of orders loaded
     */
    public int loadAllOrdersFromDatabase() {
        List<Order> allOrders = orderRepository.findAll();
        for (Order order : allOrders) {
            orderBST.insert(order);
        }
        return allOrders.size();
    }
}