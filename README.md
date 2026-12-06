# Warehouse Inventory & Order Priority System

## Project Overview

This is a Spring Boot application that implements a warehouse inventory management system with order prioritization using a custom Binary Search Tree (BST) implementation and manual Insertion Sort algorithm. The project demonstrates core data structures and algorithms concepts while following professional Spring Boot architecture patterns.

## Features

- **Product Management**: Full CRUD operations for products with price and stock tracking
- **Customer Management**: Customer registration and management with email validation
- **Order Management**: Order creation with priority levels (1-10) and order items
- **Priority Queue via BST**: Custom Binary Search Tree implementation for order prioritization
- **Manual Sorting**: Insertion Sort implementation for product sorting by price and stock
- **RESTful API**: Complete REST endpoints for all entities
- **Validation**: Comprehensive Jakarta Validation on all entities
- **Exception Handling**: Global exception handler with proper HTTP status codes
- **Testing**: Full JUnit 5 + Mockito test coverage
- **CI/CD**: GitHub Actions pipeline for automated builds and tests

## Technologies Used

- **Java 17**
- **Spring Boot 3.2.5**
- **Spring Data JPA / Hibernate**
- **MySQL** (production) / **H2** (testing)
- **Maven** for dependency management
- **Lombok** for boilerplate reduction
- **Jakarta Validation** (Bean Validation)
- **JUnit 5** + **Mockito** for testing
- **GitHub Actions** for CI/CD

## Project Architecture

```
com.feras.warehouse
├── controller          # REST API endpoints (thin controllers)
├── service             # Business logic layer
├── repository          # Data access layer (JpaRepository)
├── entity              # JPA entities with relationships
├── datastructures      # Custom BST and Sorting implementations
├── dto                 # Data Transfer Objects
├── exception           # Custom exceptions and global handler
├── config              # Spring configuration (bean registration)
├── validation          # Validation tests
└── WarehouseInventoryOrderPrioritySystemApplication.java
```

### Layer Responsibilities

| Layer | Responsibility |
|-------|----------------|
| Controller | HTTP request/response handling, validation delegation |
| Service | Business logic, transaction management, data structure operations |
| Repository | Database operations via Spring Data JPA |
| Entity | JPA mappings, relationships, validation constraints |
| DataStructures | Manual BST and Insertion Sort implementations |

## Database Design

### Entity Relationship Diagram

```
┌─────────────┐       ┌─────────────┐       ┌─────────────┐       ┌─────────────┐
│   Customer  │       │    Order    │       │  OrderItem  │       │   Product   │
├─────────────┤       ├─────────────┤       ├─────────────┤       ├─────────────┤
│ id (PK)     │◄──────│ customer_id │       │ order_id    │       │ id (PK)     │
│ name        │       │ id (PK)     │◄──────│ product_id  │──────►│ name        │
│ email (UK)  │       │ orderDate   │       │ id (PK)     │       │ price       │
└─────────────┘       │ priority    │       │ quantity    │       │ stock       │
                      └─────────────┘       └─────────────┘       └─────────────┘
                             │
                    ┌────────┴────────┐
                    │   @OneToMany    │
                    │   @ManyToOne     │
                    └─────────────────┘
```

### JPA Relationships

| Relationship | Type | Mapping |
|--------------|------|---------|
| Customer → Orders | OneToMany | `mappedBy = "customer"`, cascade ALL, orphanRemoval |
| Order → Customer | ManyToOne | `@JoinColumn(name = "customer_id")` |
| Order → OrderItems | OneToMany | `mappedBy = "order"`, cascade ALL, orphanRemoval |
| OrderItem → Order | ManyToOne | `@JoinColumn(name = "order_id")` |
| Product → OrderItems | OneToMany | `mappedBy = "product"`, cascade ALL, orphanRemoval |
| OrderItem → Product | ManyToOne | `@JoinColumn(name = "product_id")` |

## Binary Search Tree Design

### OrderNode
- Contains: `Order order`, `OrderNode left`, `OrderNode right`

### OrderBST Operations

| Operation | Description | Time Complexity |
|-----------|-------------|-----------------|
| `insert(Order)` | Adds order based on priority | O(h) avg, O(n) worst |
| `inorder()` | Returns orders sorted ascending | O(n) |
| `findHighest()` | Returns max priority order | O(h) |
| `findLowest()` | Returns min priority order | O(h) |
| `search(int)` | Finds order by exact priority | O(h) |

### BST Ordering Rules
```
Lower priority (1) → LEFT subtree
Higher priority (10) → RIGHT subtree
Duplicate priorities → RIGHT subtree (per requirements)
```

### Inorder Traversal Result
Returns orders from **lowest priority to highest priority** (ascending order).

## Sorting Algorithm Design

### Insertion Sort Implementation

**Algorithm Choice**: Insertion Sort
- **Time Complexity**: O(n²) worst/average, O(n) best (already sorted)
- **Space Complexity**: O(1) auxiliary
- **Stable**: Yes - maintains relative order of equal elements

### ProductSortService Methods

| Method | Description |
|--------|-------------|
| `sortByPrice(List<Product>)` | Ascending by price |
| `sortByStock(List<Product>)` | Ascending by stock |
| `sortByPriceDescending(List<Product>)` | Descending by price |
| `sortByStockDescending(List<Product>)` | Descending by stock |

**Implementation Details:**
- Creates a copy of input list (non-mutating)
- Manual element comparison using `BigDecimal.compareTo()` and `Integer.compareTo()`
- Manual element shifting using `List.set()`
- No use of `Collections.sort()`, `Arrays.sort()`, `Stream.sorted()`, or any built-in sorting

## Installation

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0+ (for production)

### Clone Repository
```bash
git clone https://github.com/feraszen/Warehouse-Inventory-Order-Priority-System.git
cd Warehouse-Inventory-Order-Priority-System
```

## Configuration

### Application Properties (`src/main/resources/application.properties`)

```properties
# MySQL Database
spring.datasource.url=jdbc:mysql://localhost:3306/warehouse_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Server
server.port=8080
```

## Running the Application

```bash
# Development
mvn spring-boot:run

# Or build and run JAR
mvn clean package
java -jar target/warehouse-inventory-order-priority-system-1.0.0.jar
```

### Application URL
- Base URL: `http://localhost:8080`

## Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=OrderBSTTest
```

### Test Categories (81 tests total)

| Test Class | Count | Coverage |
|------------|-------|----------|
| `OrderBSTTest` | 11 | BST insertion, traversal, search, min/max, duplicates |
| `ProductSortServiceTest` | 14 | Price/stock sorting, stability, edge cases |
| `ProductServiceTest` | 10 | Product CRUD business logic |
| `OrderServiceTest` | 8 | Order creation, validation |
| `ProductControllerTest` | 9 | REST endpoints, validation |
| `OrderControllerTest` | 10 | Order + BST endpoints |
| `ValidationTest` | 19 | All Jakarta Validation constraints |

## GitHub Actions CI/CD Pipeline

The project includes a comprehensive GitHub Actions CI/CD pipeline defined in `.github/workflows/maven.yml`.

### Pipeline Stages

| Stage | Command | Purpose |
|-------|---------|---------|
| 1. Checkout | `actions/checkout@v4` | Fetch repository code |
| 2. Set up JDK 17 | `actions/setup-java@v4` | Install Temurin JDK 17 with Maven cache |
| 3. Build | `mvn -B clean compile` | Verify compilation |
| 4. Test | `mvn -B test` | Execute all 81 JUnit tests |
| 5. Package | `mvn -B package -DskipTests` | Build JAR artifact |
| 6. Verify | `ls -la target/*.jar` | Confirm build artifacts exist |

### Pipeline Triggers

- Push to `main` or `master` branch
- Pull request against `main` or `master`

### Pipeline Guarantees

- **Workflow FAILS** if compilation fails
- **Workflow FAILS** if any of the 81 tests fail
- **Workflow FAILS** if packaging fails
- Runs on Ubuntu latest with 2GB Maven heap

## API Documentation

### Products

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/products` | Get all products |
| GET | `/products/{id}` | Get product by ID |
| POST | `/products` | Create product |
| PUT | `/products/{id}` | Update product |
| DELETE | `/products/{id}` | Delete product |
| GET | `/products/sorted?by=price` | Products sorted by price |
| GET | `/products/sorted?by=stock` | Products sorted by stock |

### Customers

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/customers` | Get all customers |
| GET | `/customers/{id}` | Get customer by ID |
| POST | `/customers` | Create customer |
| PUT | `/customers/{id}` | Update customer |
| DELETE | `/customers/{id}` | Delete customer |

### Orders

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/orders` | Create order |
| GET | `/orders` | Get all orders |
| GET | `/orders/{id}` | Get order by ID |

### Priority BST Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/orders/add-to-priority-tree?orderId={id}` | Add order to BST |
| GET | `/orders/priority/inorder` | Get inorder traversal (sorted) |
| GET | `/orders/priority/highest` | Get highest priority order |
| GET | `/orders/priority/lowest` | Get lowest priority order |

## Example Requests

### Create Product
```bash
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{"name": "Laptop", "price": 999.99, "stock": 10}'
```

### Create Customer
```bash
curl -X POST http://localhost:8080/customers \
  -H "Content-Type: application/json" \
  -d '{"name": "John Doe", "email": "john@example.com"}'
```

### Create Order
```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1, "priorityLevel": 5, "orderItems": [{"productId": 1, "quantity": 2}]}'
```

### Add Order to Priority Tree
```bash
curl -X POST "http://localhost:8080/orders/add-to-priority-tree?orderId=1"
```

### Get Inorder Traversal (Sorted by Priority)
```bash
curl http://localhost:8080/orders/priority/inorder
```

### Get Highest Priority Order
```bash
curl http://localhost:8080/orders/priority/highest
```

### Get Lowest Priority Order
```bash
curl http://localhost:8080/orders/priority/lowest
```

### Get Products Sorted by Price
```bash
curl "http://localhost:8080/products/sorted?by=price"
```

### Get Products Sorted by Stock
```bash
curl "http://localhost:8080/products/sorted?by=stock"
```

## Example Responses

### Product Response
```json
{
  "id": 1,
  "name": "Laptop",
  "price": 999.99,
  "stock": 10,
  "orderItems": []
}
```

### Customer Response
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "orders": []
}
```

### Order Response
```json
{
  "id": 1,
  "orderDate": "2024-01-15",
  "priorityLevel": 5,
  "customer": {"id": 1, "name": "John Doe", "email": "john@example.com"},
  "orderItems": [
    {"id": 1, "quantity": 2, "product": {"id": 1, "name": "Laptop", "price": 999.99, "stock": 10}}
  ]
}
```

### Inorder Traversal Response
```json
[
  {"id": 3, "priorityLevel": 1},
  {"id": 1, "priorityLevel": 3},
  {"id": 2, "priorityLevel": 7},
  {"id": 4, "priorityLevel": 10}
]
```

### Validation Error Response
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid input data",
  "validationErrors": {
    "name": "Product name is required",
    "price": "Price must be greater than zero"
  }
}
```

## Project Structure

```
Warehouse-Inventory-Order-Priority-System/
├── .github/workflows/maven.yml          # CI/CD pipeline
├── pom.xml                              # Maven configuration
├── README.md                            # This file
├── THEORY_ANSWERS.md                    # Theory question answers
├── AI_USAGE.md                          # AI usage declaration
├── src/
│   ├── main/
│   │   ├── java/com/feras/warehouse/
│   │   │   ├── controller/              # REST controllers
│   │   │   ├── service/                 # Business logic
│   │   │   ├── repository/              # JPA repositories
│   │   │   ├── entity/                  # JPA entities
│   │   │   ├── datastructures/          # BST & Sorting
│   │   │   ├── dto/                     # Data Transfer Objects
│   │   │   ├── exception/               # Exceptions & handler
│   │   │   ├── config/                  # Bean configuration
│   │   │   └── WarehouseInventoryOrderPrioritySystemApplication.java
│   │   └── resources/
│   │       └── application.properties   # Configuration
│   └── test/
│       └── java/com/feras/warehouse/
│           ├── controller/              # Controller tests (19)
│           ├── service/                 # Service tests (18)
│           ├── datastructures/          # BST & Sorting tests (25)
│           └── validation/              # Validation tests (19)
└── target/                              # Build output
```

## Future Improvements

1. **Tree Balancing**: Implement AVL or Red-Black tree for guaranteed O(log n) operations
2. **Caching**: Add Redis caching for frequently accessed products/orders
3. **Pagination**: Implement pagination for large dataset endpoints
4. **Authentication**: Add Spring Security with JWT tokens
5. **Audit Logging**: Track all changes with Hibernate Envers
6. **API Documentation**: Add OpenAPI/Swagger UI
7. **Docker Support**: Add Dockerfile and docker-compose for containerization
8. **Metrics**: Add Micrometer/Prometheus for monitoring
9. **Bulk Operations**: Batch insert/update for orders and products
10. **Order Status**: Add order status tracking (PENDING, SHIPPED, DELIVERED, CANCELLED)

## AI Usage Declaration

See [AI_USAGE.md](AI_USAGE.md) for details on AI assistance during development.

## Author

**Feras Keyin**  
Semester 4 Final Solo Project  
Software Development & Data Structures Course