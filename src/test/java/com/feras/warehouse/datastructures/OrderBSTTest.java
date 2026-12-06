package com.feras.warehouse.datastructures;

import com.feras.warehouse.entity.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for OrderBST - Binary Search Tree implementation.
 * Tests cover insertion, traversal, search, and priority finding.
 */
class OrderBSTTest {

    private OrderBST bst;

    @BeforeEach
    void setUp() {
        bst = new OrderBST();
    }

    private Order createOrder(int priority) {
        Order order = new Order();
        order.setId((long) priority);
        order.setPriorityLevel(priority);
        order.setOrderDate(LocalDate.now());
        return order;
    }

    @Test
    @DisplayName("BST insertion - single node")
    void testInsertSingleNode() {
        Order order = createOrder(5);
        bst.insert(order);

        assertEquals(1, bst.size());
        assertFalse(bst.isEmpty());
        assertEquals(order, bst.findHighest().orElse(null));
        assertEquals(order, bst.findLowest().orElse(null));
    }

    @Test
    @DisplayName("BST insertion - multiple nodes with different priorities")
    void testInsertMultipleNodes() {
        bst.insert(createOrder(5));
        bst.insert(createOrder(3));
        bst.insert(createOrder(7));
        bst.insert(createOrder(1));
        bst.insert(createOrder(9));

        assertEquals(5, bst.size());
    }

    @Test
    @DisplayName("BST highest priority - rightmost node")
    void testFindHighestPriority() {
        bst.insert(createOrder(3));
        bst.insert(createOrder(1));
        bst.insert(createOrder(7));
        bst.insert(createOrder(5));
        bst.insert(createOrder(10));

        Optional<Order> highest = bst.findHighest();
        assertTrue(highest.isPresent());
        assertEquals(10, highest.get().getPriorityLevel());
    }

    @Test
    @DisplayName("BST lowest priority - leftmost node")
    void testFindLowestPriority() {
        bst.insert(createOrder(3));
        bst.insert(createOrder(1));
        bst.insert(createOrder(7));
        bst.insert(createOrder(5));
        bst.insert(createOrder(10));

        Optional<Order> lowest = bst.findLowest();
        assertTrue(lowest.isPresent());
        assertEquals(1, lowest.get().getPriorityLevel());
    }

    @Test
    @DisplayName("BST inorder traversal - returns sorted order (ascending)")
    void testInorderTraversal() {
        bst.insert(createOrder(5));
        bst.insert(createOrder(2));
        bst.insert(createOrder(8));
        bst.insert(createOrder(1));
        bst.insert(createOrder(6));
        bst.insert(createOrder(9));
        bst.insert(createOrder(3));

        List<Order> inorder = bst.inorder();

        assertEquals(7, inorder.size());
        // Verify ascending order
        for (int i = 1; i < inorder.size(); i++) {
            assertTrue(inorder.get(i - 1).getPriorityLevel() <= inorder.get(i).getPriorityLevel(),
                    "Inorder should return ascending order: " + inorder.get(i - 1).getPriorityLevel() +
                            " should be <= " + inorder.get(i).getPriorityLevel());
        }
        // Verify exact sequence
        assertEquals(1, inorder.get(0).getPriorityLevel());
        assertEquals(2, inorder.get(1).getPriorityLevel());
        assertEquals(3, inorder.get(2).getPriorityLevel());
        assertEquals(5, inorder.get(3).getPriorityLevel());
        assertEquals(6, inorder.get(4).getPriorityLevel());
        assertEquals(8, inorder.get(5).getPriorityLevel());
        assertEquals(9, inorder.get(6).getPriorityLevel());
    }

    @Test
    @DisplayName("BST search - finds existing priority")
    void testSearchExistingPriority() {
        bst.insert(createOrder(5));
        bst.insert(createOrder(3));
        bst.insert(createOrder(7));

        Optional<Order> found = bst.search(3);
        assertTrue(found.isPresent());
        assertEquals(3, found.get().getPriorityLevel());

        found = bst.search(7);
        assertTrue(found.isPresent());
        assertEquals(7, found.get().getPriorityLevel());
    }

    @Test
    @DisplayName("BST search - returns empty for non-existing priority")
    void testSearchNonExistingPriority() {
        bst.insert(createOrder(5));
        bst.insert(createOrder(3));

        Optional<Order> found = bst.search(10);
        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("BST duplicate priorities - go to RIGHT")
    void testDuplicatePrioritiesGoRight() {
        Order order1 = createOrder(5);
        Order order2 = createOrder(5);
        Order order3 = createOrder(5);

        bst.insert(order1);
        bst.insert(order2);
        bst.insert(order3);

        // All three should be in the tree
        assertEquals(3, bst.size());

        // Inorder should show all three 5s
        List<Order> inorder = bst.inorder();
        assertEquals(3, inorder.size());
        assertEquals(5, inorder.get(0).getPriorityLevel());
        assertEquals(5, inorder.get(1).getPriorityLevel());
        assertEquals(5, inorder.get(2).getPriorityLevel());
    }

    @Test
    @DisplayName("BST empty tree operations")
    void testEmptyTreeOperations() {
        assertTrue(bst.isEmpty());
        assertEquals(0, bst.size());
        assertFalse(bst.findHighest().isPresent());
        assertFalse(bst.findLowest().isPresent());
        assertFalse(bst.search(5).isPresent());
        assertTrue(bst.inorder().isEmpty());
    }

    @Test
    @DisplayName("BST clear removes all nodes")
    void testClear() {
        bst.insert(createOrder(5));
        bst.insert(createOrder(3));
        bst.insert(createOrder(7));

        bst.clear();

        assertTrue(bst.isEmpty());
        assertEquals(0, bst.size());
    }

    @Test
    @DisplayName("BST insert null throws exception")
    void testInsertNullThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> bst.insert(null));
    }
}