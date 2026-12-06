# Theory Answers

These answers address the eleven application theory questions in the final project brief and describe the implemented manual BST and Insertion Sort.

Let **n** be the number of stored orders or products, as appropriate, and **h** the BST height. Complexity refers to the in-memory algorithms, excluding database access and HTTP serialization.

## Binary Search Tree

### 1. Why does inorder traversal return sorted results?

The tree stores lower priorities in the left subtree and higher or equal priorities in the right subtree. Inorder visits **left subtree → current node → right subtree**. Therefore it visits every smaller value before the current value, and every larger or equal value afterward. Applying this rule recursively produces a nondecreasing sequence, including duplicate priorities.

For example, inserting priorities `5, 2, 8, 5` produces inorder priorities `2, 5, 5, 8`. In this project, a larger number means higher priority: 10 is highest and 1 is lowest.

Traversal visits every node once: **O(n) time**. The returned list occupies O(n) space, and recursion uses O(h) stack space.

### 2. What happens when inserting 1, 2, 3, 4, 5?

Each new value is larger than the previous ones, so it follows right links to the end:

```text
1
 \
  2
   \
    3
     \
      4
       \
        5
```

The tree becomes a chain rather than a branching structure. Its height is proportional to its node count. Inserting the next larger value or finding the maximum takes O(n) time. Building a chain of n distinct increasing values takes O(n²) total insertion time.

The example uses five valid priorities. Actual priorities are limited to 1–10, so an indefinitely increasing sequence of distinct priorities is not possible in this system. However, repeated equal priorities can also create a chain. Inorder remains O(n) because it must visit all nodes regardless of shape.

### 3. What is the difference between average and worst-case complexity?

Insertion, search and finding the minimum/maximum follow a root-to-node path and take **O(h)** time.

| Operation | Classical random BST model | Worst case in this unbalanced implementation |
| --- | --- | --- |
| Insert | Expected O(log n) | O(n) |
| Search | Expected O(log n) | O(n) |
| Find highest / lowest | Expected O(log n) | O(n) |
| Inorder traversal | O(n) | O(n) |

The classical expected O(log n) result assumes distinct keys inserted in a uniformly random order. Random insertion does not guarantee a balanced tree for every input. The worst-case shape is a chain, where h is proportional to n.

**Important for this project:** priorities have only ten possible values and equal priorities are stored as separate nodes. The distinct-key random-permutation assumption does not apply to this workload. Many duplicate priorities can make long paths even if orders arrive randomly. Therefore O(log n) is not a guaranteed or established average for this application's actual data. The reliable statement for this implementation is **O(h), with O(n) worst case**.

A search can stop early when it finds a matching priority; not every search necessarily traverses the full height. Calling findHighest or findLowest on an empty tree returns an empty Optional.

### 4. Where are duplicate priorities placed, and why?

**This project chooses to insert equal priorities into the right subtree.** The assignment asks for a consistent duplicate policy and an explanation; it does not mandate the right side.

The insertion rule is:

```java
if (newPriority < currentPriority) {
    current.setLeft(insertRecursive(current.getLeft(), order));
} else {
    current.setRight(insertRecursive(current.getRight(), order));
}
```

This preserves the invariant **left < node ≤ right**, keeps every order rather than discarding duplicate priorities, and lets inorder return equal values consecutively. Choosing the left side consistently would also be a possible design, using a different invariant.

The tradeoff is that duplicates can increase height substantially: n equal priorities form a right chain. Search by priority returns one matching order, not all orders with that priority. Different orders sharing a priority are valid; repeatedly inserting the same order ID is a separate issue, and the current insertion API does not prevent that.

A future design could store a list of orders at each distinct-priority node. Balancing or changing the duplicate representation would be an additional improvement, not a feature of the current implementation.

## Sorting Algorithm

### 5. How does the sorting algorithm work? Give a small example.

The project uses **Insertion Sort**, one of the algorithms allowed by the brief. It grows a sorted prefix of the list.

For product prices `[30, 10, 20]`:

1. Treat the first price, `30`, as an already sorted prefix.
2. Take `10`. Compare it with `30`, shift `30` one position right, and insert `10` at the beginning: `[10, 30, 20]`.
3. Take `20`. Shift `30` right. Since `10 <= 20`, stop shifting and insert after `10`: `[10, 20, 30]`.

The implementation starts at index 1, compares with index i − 1 and moves left while preceding values are greater than the current value. It uses BigDecimal.compareTo for prices and Integer.compareTo for stock. Comparison methods are not sorting algorithms; the element movements and ordering are implemented manually.

Stock sorting uses the same procedure with stock values. Since equal values are not shifted past the current item, the sort is stable. The HTTP endpoints return ascending order; descending methods also exist internally.

### 6. What is the time complexity?

| Case | Time | Reason |
| --- | --- | --- |
| Best | O(n) | Already sorted input; no element shifts are needed |
| Average | O(n²) | Under a random ordering of distinct values, many preceding elements must move |
| Worst | O(n²) | Reverse-sorted distinct values require the maximum number of shifts |

The number of shifts equals the number of inversions in the input. Thus the sorting phase takes O(n + inversions) time on the ArrayList used here.

The loop needs **O(1)** extra space on its working list. However, ProductSortService first copies the input into a new ArrayList to avoid modifying the original, so **the complete implementation uses O(n) additional space** in every case.

### 7. When does Insertion Sort perform well?

It is useful for small lists and lists with few inversions. For already sorted input it runs in O(n); with only a few out-of-order elements, relatively few shifts are needed. It is also simple to implement and stable.

“Nearly sorted” is not an unconditional O(n) guarantee: the cost depends on the number of inversions. The current API sorts an entire retrieved list; it does not implement a streaming or incremental update interface.

### 8. Is it suitable for very large datasets?

Usually not for a large, arbitrarily ordered collection. Quadratic time means doubling input size can roughly quadruple sorting work in comparable average/worst-case conditions. This implementation also loads all products and creates another list, which increases memory use.

There is no universal product-count threshold: acceptable performance depends on hardware, ordering, frequency and latency requirements. For production-scale persisted data, indexed SQL ordering and pagination may be more appropriate. For large in-memory lists, an O(n log n) algorithm could be considered outside this assignment's manual-algorithm restrictions.

## System Design

### 9. Why sort in the application instead of the database?

For this assignment, application sorting demonstrates the required manual algorithm and makes its comparisons, shifts and complexity visible. It can also sort computed fields or data combined from different sources after retrieval. Sorting a small collection already in memory can be reasonable.

This is a tradeoff, not a claim that application Insertion Sort is faster than SQL. The current product service retrieves all products and then sorts them. With a large SQL dataset, an ORDER BY query, suitable indexes and pagination can avoid loading every row into the application. The database's query plan and the amount of data transferred matter.

The brief requires manual sorting and specifically excludes Collections.sort() and Stream.sorted(). The implementation does not delegate ordering to another built-in sort. Replacing it with database sorting would bypass the algorithm demonstration required here.

### 10. What is one advantage of using a BST in this system?

The same structure supports inserting orders, retrieving orders in priority order, and finding the highest and lowest numeric priorities without sorting the entire collection after every insertion.

Highest follows right links, lowest follows left links, and both take O(h). Inorder returns all n entries in O(n). This makes the relationship between the priority ordering rule and the operations easy to demonstrate.

These advantages depend on the tree shape. A heap would offer a different set of tradeoffs: it supports efficient access to an extreme but does not directly provide sorted traversal of all entries.

### 11. What is one limitation of the current design?

The main algorithmic limitation is that **the BST does not rebalance itself**. Sorted insertion or many equal priorities can create long paths, making insertion and min/max retrieval O(n) in the worst case. Recursive operations can also exhaust the call stack on a sufficiently deep tree.

Additional limitations of the implementation are:

- The shared tree is kept in memory and is lost on restart; SQL orders remain, but tree membership is not automatically reconstructed.
- Adding an order to the tree is a separate API operation, not automatic on order creation.
- Concurrent tree modifications are not synchronized.
- Repeatedly adding the same order ID can create duplicate tree entries.
- There is no individual-node deletion operation; clear removes the entire tree.

Possible future improvements include grouping equal-priority orders at one node, balancing distinct-key nodes, validating duplicate IDs, synchronizing access, and rebuilding membership on startup. These are proposals and are not claimed as completed features.
