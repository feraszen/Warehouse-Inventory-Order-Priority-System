# Theory Answers

This document answers the theoretical questions about the data structures and algorithms implemented in this project.

---

## Binary Search Tree (BST)

### 1. Inorder Traversal

**What is inorder traversal and what does it produce in a BST?**

Inorder traversal visits nodes in the order: **Left → Root → Right**. 

In a properly constructed BST where:
- Left subtree contains values **less than** the node
- Right subtree contains values **greater than or equal to** the node

Inorder traversal produces a **sorted sequence in ascending order**.

In this project's `OrderBST`, the inorder traversal returns orders sorted from **lowest priority (1) to highest priority (10)**. This is because lower priorities go left and higher/duplicate priorities go right, so the leftmost node has the minimum priority and the rightmost has the maximum.

### 2. Worst Case Time Complexity

**What is the worst-case time complexity for BST operations?**

| Operation | Worst Case | Condition |
|-----------|------------|-----------|
| Insert | **O(n)** | Tree degenerates to a linked list (all insertions on one side) |
| Search | **O(n)** | Tree is completely unbalanced |
| Find Min/Max | **O(n)** | Tree is a linear chain |
| Inorder Traversal | **O(n)** | Always visits all nodes |

**When does worst case occur?**
- Inserting already sorted data (e.g., priorities 1, 2, 3, 4, 5... creates a right-skewed tree)
- Inserting reverse sorted data (creates left-skewed tree)
- Any insertion pattern that creates a linear structure instead of a balanced tree

In this project, if orders arrive with strictly increasing or decreasing priority levels, the BST becomes a linked list, degrading all operations to O(n).

### 3. Average Case Time Complexity

**What is the average-case time complexity for BST operations?**

| Operation | Average Case |
|-----------|--------------|
| Insert | **O(log n)** |
| Search | **O(log n)** |
| Find Min/Max | **O(log n)** |
| Inorder Traversal | **O(n)** |

**Why O(log n) on average?**
For randomly distributed insertions, the expected height of a BST is approximately **1.39 × log₂(n)** (or ~2.77 × ln(n)). This assumes all insertion permutations are equally likely. The tree remains roughly balanced with high probability.

### 4. Duplicate Insertion Strategy

**How does this BST handle duplicate priority values?**

**Strategy: Duplicates go to the RIGHT subtree.**

```java
// In OrderBST.insertRecursive():
if (newPriority < currentPriority) {
    // Lower priority → LEFT
    current.setLeft(insertRecursive(current.getLeft(), order));
} else {
    // Higher priority OR DUPLICATE → RIGHT
    current.setRight(insertRecursive(current.getRight(), order));
}
```

**Rationale:**
- Consistent with requirement: "Duplicate priorities → RIGHT"
- Maintains BST property: left < root ≤ right
- Inorder traversal still produces correct sorted order (duplicates appear consecutively)
- Simpler than storing counts or lists at nodes

**Trade-offs:**
- Increases tree height slightly (worst case: all same priority = linked list)
- Search finds only the first occurrence (could be modified to find all)

### 5. Tree Balancing Issues

**What are the balancing issues with a basic BST?**

A basic BST has **no self-balancing mechanism**. Problems include:

1. **Height Degeneration**: Sequential insertions create O(n) height
2. **No Rebalancing**: No rotations or restructuring after insert/delete
3. **Performance Unpredictability**: Same operations can be O(log n) or O(n) depending on insertion order

**Impact on this project:**
- If orders come in priority order (1, 2, 3...), tree becomes right-skewed
- Search/insert degrades to linear scan
- No automatic recovery

**Solutions (for future improvement):**
| Approach | Description | Complexity |
|----------|-------------|------------|
| **AVL Tree** | Height-balanced, strict balance factor ≤ 1 | O(log n) guaranteed |
| **Red-Black Tree** | Color-based balancing, relaxed balance | O(log n) guaranteed |
| **Splay Tree** | Moves accessed nodes to root | Amortized O(log n) |
| **Treap** | BST + heap priorities (randomized) | Expected O(log n) |

---

## Sorting Algorithm

### 1. Algorithm Explanation

**Which sorting algorithm was implemented and how does it work?**

**Insertion Sort** was implemented in `ProductSortService`.

**How Insertion Sort works:**
1. Start with the second element (index 1)
2. Compare current element with elements to its left
3. Shift larger elements one position right
4. Insert current element in the correct position
5. Repeat for all elements

**Pseudocode:**
```
for i = 1 to n-1:
    current = array[i]
    j = i - 1
    while j >= 0 and array[j] > current:
        array[j + 1] = array[j]  // Shift right
        j = j - 1
    array[j + 1] = current       // Insert
```

**In this project:**
- Two variants: `sortByPrice()` and `sortByStock()`
- Uses `BigDecimal.compareTo()` and `Integer.compareTo()` for comparisons
- Creates a copy of the input list (non-mutating)
- Manual shifting using `List.set(index, element)`

### 2. Complexity Analysis

| Case | Time Complexity | Space Complexity |
|------|-----------------|------------------|
| Best | **O(n)** | O(1) auxiliary (O(n) for copy) |
| Average | **O(n²)** | O(1) auxiliary |
| Worst | **O(n²)** | O(1) auxiliary |

**When does each case occur?**
- **Best O(n)**: Already sorted array - inner loop never executes
- **Worst O(n²)**: Reverse sorted - every element shifts to beginning
- **Average O(n²)**: Random order - ~n²/4 comparisons and shifts

**Space Complexity Note:**
- Algorithm itself: O(1) auxiliary (in-place on the copied array)
- This implementation: O(n) for the defensive copy of the input list

### 3. Advantages

**Why Insertion Sort for this project?**

1. **Simple Implementation**: Easy to understand, debug, and verify correctness
2. **Stable Sort**: Maintains relative order of equal elements (important for products with same price/stock)
3. **Adaptive**: O(n) on nearly sorted data (common in real inventory updates)
4. **Low Overhead**: No recursion, minimal memory allocation
5. **In-Place Friendly**: Works well on arrays/lists without extra structures
6. **Efficient for Small n**: Product catalogs typically have < 1000 items
7. **Online Algorithm**: Can sort as items arrive (streaming capability)

### 4. Limitations

**What are the limitations of Insertion Sort?**

1. **Quadratic Time**: O(n²) makes it impractical for large datasets (> 10,000 items)
2. **Not Cache-Optimal**: Poor memory access patterns compared to quicksort/mergesort
3. **No Parallelism**: Inherently sequential algorithm
4. **Shifting Overhead**: Array/List shifting is expensive vs. pointer manipulation

**When would we need a better algorithm?**
- Product catalog grows beyond ~5,000 items
- Frequent full re-sorts required
- Real-time sorting latency requirements
- Consider: Merge Sort (stable, O(n log n)), Timsort (Java's built-in, hybrid)

---

## System Design

### 1. Why BST Was Used

**Why choose a Binary Search Tree for order prioritization?**

**Requirements Fit:**
- Need **ordered access** by priority (min, max, sorted traversal)
- Need **dynamic insertion** (orders arrive over time)
- Need **search by exact priority** level
- Manual implementation required (no TreeSet/PriorityQueue)

**BST Advantages for This Use Case:**
| Need | BST Solution |
|------|--------------|
| Get highest priority | Rightmost node - O(h) |
| Get lowest priority | Leftmost node - O(h) |
| Sorted priority list | Inorder traversal - O(n) |
| Insert new order | BST insert - O(h) |
| Search by priority | BST search - O(h) |
| Range queries | Subtree traversal |

**Why not alternatives?**
- **Array/List + Sort**: O(n log n) per sort, not incremental
- **Heap/PriorityQueue**: No efficient search, no sorted traversal
- **HashMap**: No ordering
- **Linked List**: O(n) for everything

### 2. Why Manual Sorting Implementation

**Why implement Insertion Sort manually instead of using Collections.sort()?**

**Project Requirements:**
> "DO NOT USE: Collections.sort(), Arrays.sort(), Stream.sorted(), TreeSet, TreeMap, PriorityQueue, Any built-in tree data structure, Any library that bypasses BST implementation requirements"

**Educational Value:**
1. **Understanding Fundamentals**: Demonstrates how sorting actually works
2. **Algorithm Analysis**: Can analyze and explain exact complexity
3. **Customization**: Easy to modify comparison logic, add logging, etc.
4. **No Black Boxes**: Full visibility into every comparison and swap

**Practical Benefits in This Project:**
- Stable sort preserves insertion order for equal prices/stock
- Non-mutating (creates copy) prevents side effects
- Easy to add descending variants
- Works with any `Comparable` field

### 3. Design Tradeoffs

**What tradeoffs were made in the system design?**

| Decision | Tradeoff | Rationale |
|----------|----------|-----------|
| **Unbalanced BST** | Simple but O(n) worst case | Meets requirements; balancing adds complexity |
| **Recursive BST ops** | Stack overflow risk for deep trees | Cleaner code; n < 1000 in practice |
| **Insertion Sort** | O(n²) but stable and simple | Catalog size small; stability matters |
| **Defensive copying** | Extra O(n) space | Prevents mutation bugs; safer API |
| **Service-layer BST** | Single shared tree instance | Simple; not thread-safe (single-user demo) |
| **Lazy JPA loading** | N+1 query risk | Standard practice; can optimize with fetch joins |

**Notable Technical Debt:**
- `PriorityTreeService` uses a single `OrderBST` instance (not thread-safe)
- No persistence for BST state (lost on restart)
- `loadAllOrdersFromDatabase()` must be called manually
- No delete from BST (only insert/clear)

### 4. Future Scalability Improvements

**How would you scale this system for production use?**

**Data Structures:**
1. **Replace BST with balanced tree** (AVL/Red-Black) or **Skip List**
2. **Add priority queue** (heap) for O(1) max-priority access alongside BST
3. **Consider B+ Tree** for disk-based storage at scale

**Architecture:**
1. **Thread Safety**: Use `ConcurrentSkipListMap` or synchronized BST wrapper
2. **Persistence**: Store BST structure or rebuild from DB on startup
3. **Caching**: Redis for product catalog, BST state
4. **Database Indexes**: Add indexes on `priority_level`, `order_date`

**API Enhancements:**
1. **Pagination**: `Pageable` for large result sets
2. **Filtering**: Priority range queries, date ranges
3. **Batch Operations**: Bulk insert orders
4. **WebSocket**: Real-time priority updates

**Monitoring:**
1. **Metrics**: Tree height, operation latency, rebalance frequency
2. **Health Checks**: BST integrity validation
3. **Alerting**: Degraded performance detection

**Testing:**
1. **Property-based tests**: BST invariants
2. **Load tests**: Concurrent insert/search
3. **Chaos tests**: Restart recovery, data consistency

---

## Summary

This project demonstrates:
- **BST fundamentals**: Manual implementation with proper ordering rules
- **Sorting fundamentals**: Insertion Sort with stability guarantees
- **Spring Boot best practices**: Layered architecture, validation, exception handling
- **Testing discipline**: Unit tests for data structures, services, controllers, validation

The implementations prioritize **correctness and clarity** over performance optimization, suitable for the educational context and expected data volumes.

## Required worked sorting example

For prices `[30, 10, 20]`, Insertion Sort grows a sorted prefix:

1. Start with `[30]` as the sorted prefix.
2. Take `10`. Shift `30` right, then insert `10`: `[10, 30, 20]`.
3. Take `20`. Shift `30` right. Since `10 <= 20`, stop and insert after `10`: `[10, 20, 30]`.

Stock sorting uses exactly the same steps with stock values. Equal values are not shifted past each other, so the sort is stable. Best time is O(n); average and worst time are O(n²). This implementation copies the input, so total additional space is O(n), although the sorting loop itself needs O(1) extra space.

## Why sort in the application instead of the database?

In this assignment, application sorting demonstrates the required manual algorithm and lets us inspect each comparison and movement. It can also sort computed values or data combined from multiple sources after retrieval, and is reasonable for small collections already in memory. This implementation retrieves all products before sorting.

Database `ORDER BY` is generally preferable for large persisted datasets, especially with suitable indexes and pagination: it avoids transferring all rows just to produce a small sorted page. Application sorting is an educational design choice here, not a claim that Insertion Sort outperforms SQL sorting. A production design would weigh data volume, indexes, memory, network transfer and query plans.
