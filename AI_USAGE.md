# AI Usage Declaration

This document describes how AI assistance was used during the development of this project.

---

## Where AI Was Used

### 1. Project Setup & Configuration
- **Maven pom.xml**: AI helped structure dependencies, versions, and plugin configurations
- **application.properties**: AI provided MySQL and JPA configuration templates
- **Spring Boot Application class**: Standard boilerplate

### 2. Entity Design & JPA Relationships
- **Entity Classes (Product, Customer, Order, OrderItem)**: AI assisted with:
  - JPA annotations (@Entity, @Table, @Id, @GeneratedValue, @Column)
  - Relationship mappings (@OneToMany, @ManyToOne, @JoinColumn)
  - Cascade types and orphanRemoval settings
  - Lombok annotations (@Getter, @Setter, @Builder, etc.)
  - Jakarta Validation constraints (@NotBlank, @NotNull, @Positive, @Min, @Max, @Email)

### 3. Repository Layer
- **JpaRepository interfaces**: Standard Spring Data JPA boilerplate

### 4. Data Structures Implementation

#### Binary Search Tree (OrderBST & OrderNode)
- **OrderNode**: Simple node class with Order data and left/right pointers
- **OrderBST**: Core BST implementation including:
  - `insert()` with recursive helper
  - `inorder()` traversal returning sorted list
  - `findHighest()` and `findLowest()` (iterative)
  - `search()` for exact priority match
  - Duplicate handling strategy (go RIGHT)
  - Utility methods: size(), isEmpty(), clear()

**Key Design Decision (Human)**: The decision to send duplicates to the RIGHT subtree was made by the student based on project requirements ("Duplicate priorities → RIGHT"). The recursive implementation pattern was suggested by AI but reviewed and approved.

#### Insertion Sort (ProductSortService)
- **Algorithm Choice**: Insertion Sort selected by student (requirement: "Preferred algorithm: Insertion Sort")
- **Implementation**: AI provided the Insertion Sort pattern adapted for:
  - `BigDecimal` price comparison using `.compareTo()`
  - `Integer` stock comparison using `.compareTo()`
  - Defensive copying (non-mutating)
  - Ascending and descending variants
  - Stability preservation

### 5. Service Layer
- **ProductService, CustomerService, OrderService, PriorityTreeService**:
  - Transaction management (@Transactional)
  - Repository integration
  - Business logic delegation to data structures
  - Exception handling (ResourceNotFoundException)
  - Helper methods for bidirectional relationship management

### 6. Controller Layer
- **ProductController, CustomerController, OrderController**:
  - REST endpoint mappings matching requirements exactly
  - @Valid annotation for request validation
  - Proper HTTP status codes (200, 201, 204, 400, 404)
  - Request/response handling

### 7. Exception Handling
- **Custom Exceptions**: ResourceNotFoundException, InvalidDataException
- **GlobalExceptionHandler**: @RestControllerAdvice handling:
  - MethodArgumentNotValidException (validation errors)
  - ConstraintViolationException
  - ResourceNotFoundException (404)
  - InvalidDataException (400)
  - IllegalArgumentException (400)
  - Generic Exception (500)
  - Structured ErrorResponse with timestamp, status, error, message, validationErrors

### 8. DTOs
- **OrderRequestDTO**: For order creation with nested OrderItemRequestDTO
- Validation annotations on DTO fields

### 9. Testing
- **OrderBSTTest**: 12 test cases covering insertion, traversal, search, min/max, duplicates, edge cases
- **ProductSortServiceTest**: 14 test cases covering price/stock sorting, duplicates, edge cases, stability
- **ProductServiceTest**: 8 test cases with Mockito mocks
- **OrderServiceTest**: 7 test cases with Mockito mocks
- **ProductControllerTest**: 9 test cases with @WebMvcTest
- **OrderControllerTest**: 10 test cases with @WebMvcTest
- **ValidationTest**: 18 test cases for all Jakarta Validation constraints

### 10. CI/CD
- **GitHub Actions workflow** (.github/workflows/maven.yml):
  - Ubuntu latest, Temurin JDK 17
  - Maven caching
  - Compile, test, package steps
  - Artifact verification

### 11. Documentation
- **README.md**: Complete project documentation with all required sections
- **THEORY_ANSWERS.md**: Detailed answers to all theory questions
- **AI_USAGE.md**: This document

---

## How AI Assisted Development

| Area | AI Role | Human Oversight |
|------|---------|-----------------|
| Code Generation | Wrote boilerplate, patterns, implementations | Reviewed every file, verified requirements compliance |
| Architecture | Suggested package structure, layer separation | Approved final architecture |
| Algorithms | Provided Insertion Sort and BST patterns | Verified correctness, adapted to project types |
| Testing | Generated test cases for all scenarios | Validated test coverage matches requirements |
| Documentation | Structured and drafted all markdown files | Verified accuracy, added project-specific details |
| Configuration | Provided Maven, Spring Boot, MySQL configs | Adjusted for project specifics |

---

## What AI Did NOT Do

- **Make Final Implementation Decisions**: Every design choice was reviewed and approved
- **Skip Requirements**: All requirements from the specification were verified
- **Write Tests Without Review**: All tests were checked for correctness
- **Use Prohibited Libraries**: No Collections.sort(), TreeSet, PriorityQueue, etc. were used
- **Decide on Data Structure Details**: BST ordering rules, duplicate strategy, sorting algorithm choice were human decisions

---

## Verification Performed by Student

1. **Requirements Compliance Checklist**: Every requirement from the specification was verified:
   - ✅ All 4 entities with correct fields
   - ✅ All 5 JPA relationships with correct mappings
   - ✅ Package structure matches exactly
   - ✅ 4 Repositories extending JpaRepository
   - ✅ 4 Services + PriorityTreeService + ProductSortService
   - ✅ Manual BST (OrderNode, OrderBST) with all required operations
   - ✅ Manual Insertion Sort (no built-in sorting)
   - ✅ All REST endpoints as specified
   - ✅ Jakarta Validation on all entities
   - ✅ Global exception handling
   - ✅ All 11 mandatory test categories
   - ✅ GitHub Actions CI pipeline
   - ✅ All 3 documentation files

2. **Code Quality Review**:
   - No prohibited libraries used
   - Manual BST implementation verified
   - Manual sorting implementation verified
   - Proper validation annotations
   - Correct HTTP status codes
   - Proper JPA relationships with cascade/orphanRemoval

3. **Build & Test Verification**:
   - `mvn clean compile` - successful
   - `mvn test` - all tests passing
   - `mvn package` - JAR created

---

## Statement

**All final implementation decisions, validation, testing, and submission review were performed by the student (Feras Keyin).**

AI was used as a development assistant for code generation, pattern suggestions, and documentation drafting. Every line of code was reviewed, every requirement was verified, and all architectural decisions were made by the student. The project represents the student's understanding and implementation of the required data structures, algorithms, and Spring Boot architecture.

---

**Author**: Feras Keyin  
**Date**: December 2024  
**Course**: Semester 4 - Software Development & Data Structures  
**Project**: Final Solo Project - Warehouse Inventory & Order Priority System