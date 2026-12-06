package com.feras.warehouse.datastructures;

import com.feras.warehouse.entity.Order;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Binary Search Tree implementation for Order priority management.
 *
 * BST Ordering Rules:
 * - Lower priority → LEFT subtree
 * - Higher priority → RIGHT subtree
 * - Duplicate priorities → RIGHT subtree (project design choice)
 *
 * This is a manual implementation - NO Java Tree libraries used.
 */
public class OrderBST {

    private OrderNode root;

    public OrderBST() {
        this.root = null;
    }

    /**
     * Inserts an order into the BST based on priority level.
     * Lower priority goes left, higher/equal goes right.
     *
     * @param order the order to insert
     */
    public void insert(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        root = insertRecursive(root, order);
    }

    private OrderNode insertRecursive(OrderNode current, Order order) {
        if (current == null) {
            return new OrderNode(order);
        }

        int currentPriority = current.getOrder().getPriorityLevel();
        int newPriority = order.getPriorityLevel();

        // Lower priority → LEFT
        if (newPriority < currentPriority) {
            current.setLeft(insertRecursive(current.getLeft(), order));
        }
        // Higher priority OR duplicate priority → RIGHT (project design choice)
        else {
            current.setRight(insertRecursive(current.getRight(), order));
        }

        return current;
    }

    /**
     * Returns all orders in sorted order (inorder traversal).
     * Inorder of BST gives ascending order by priority.
     *
     * @return list of orders sorted by priority (lowest to highest)
     */
    public List<Order> inorder() {
        List<Order> result = new ArrayList<>();
        inorderRecursive(root, result);
        return result;
    }

    private void inorderRecursive(OrderNode node, List<Order> result) {
        if (node != null) {
            inorderRecursive(node.getLeft(), result);
            result.add(node.getOrder());
            inorderRecursive(node.getRight(), result);
        }
    }

    /**
     * Finds the order with the highest priority (rightmost node).
     *
     * @return Optional containing the highest priority order, or empty if tree is empty
     */
    public Optional<Order> findHighest() {
        if (root == null) {
            return Optional.empty();
        }

        OrderNode current = root;
        while (current.getRight() != null) {
            current = current.getRight();
        }
        return Optional.of(current.getOrder());
    }

    /**
     * Finds the order with the lowest priority (leftmost node).
     *
     * @return Optional containing the lowest priority order, or empty if tree is empty
     */
    public Optional<Order> findLowest() {
        if (root == null) {
            return Optional.empty();
        }

        OrderNode current = root;
        while (current.getLeft() != null) {
            current = current.getLeft();
        }
        return Optional.of(current.getOrder());
    }

    /**
     * Searches for an order with the exact priority level.
     * Returns the first match found (since duplicates go right, this finds the first).
     *
     * @param priorityLevel the priority level to search for
     * @return Optional containing the order if found, or empty if not found
     */
    public Optional<Order> search(int priorityLevel) {
        return searchRecursive(root, priorityLevel);
    }

    private Optional<Order> searchRecursive(OrderNode node, int priorityLevel) {
        if (node == null) {
            return Optional.empty();
        }

        int currentPriority = node.getOrder().getPriorityLevel();

        if (priorityLevel == currentPriority) {
            return Optional.of(node.getOrder());
        } else if (priorityLevel < currentPriority) {
            return searchRecursive(node.getLeft(), priorityLevel);
        } else {
            return searchRecursive(node.getRight(), priorityLevel);
        }
    }

    /**
     * Checks if the tree is empty.
     *
     * @return true if tree has no nodes, false otherwise
     */
    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Returns the number of nodes in the tree.
     *
     * @return count of nodes
     */
    public int size() {
        return sizeRecursive(root);
    }

    private int sizeRecursive(OrderNode node) {
        if (node == null) {
            return 0;
        }
        return 1 + sizeRecursive(node.getLeft()) + sizeRecursive(node.getRight());
    }

    /**
     * Clears the tree.
     */
    public void clear() {
        root = null;
    }
}