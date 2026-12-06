package com.feras.warehouse.datastructures;

import com.feras.warehouse.entity.Order;
import lombok.Getter;
import lombok.Setter;

/**
 * Node for the Binary Search Tree storing Order objects.
 *
 * BST Property:
 * - Lower priority values go to the LEFT
 * - Higher priority values go to the RIGHT
 * - Duplicate priorities go to the RIGHT (project design choice)
 */
@Getter
@Setter
public class OrderNode {

    private Order order;
    private OrderNode left;
    private OrderNode right;

    public OrderNode(Order order) {
        this.order = order;
        this.left = null;
        this.right = null;
    }
}