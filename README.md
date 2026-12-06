# Warehouse Inventory & Order Priority System

[![CI Pipeline](https://github.com/feraszen/Warehouse-Inventory-Order-Priority-System/actions/workflows/maven.yml/badge.svg)](https://github.com/feraszen/Warehouse-Inventory-Order-Priority-System/actions/workflows/maven.yml)

Spring Boot backend for warehouse products, customers and orders. Order priority is managed with a manually implemented Binary Search Tree (BST); products are sorted using manual Insertion Sort. A static dashboard is included as an additional interface.

## Stack and architecture

- Java 17 target, Spring Boot 3.5.16, Maven.
- Spring Data JPA / Hibernate and MySQL for local application data.
- H2 for the order-items integration tests.
- Jakarta Validation, Lombok, JUnit 5, Mockito and MockMvc.
- GitHub Actions for continuous integration (CI). The workflow does not deploy the application.

| Package | Responsibility |
| --- | --- |
| `controller` | HTTP routing, request validation and responses |
| `service` | Business logic, transactions and repository integration |
| `repository` | Four Spring Data `JpaRepository` interfaces |
| `entity` | Product, Customer, Order and OrderItem JPA mappings |
| `dto` | OrderRequestDTO and OrderItemRequestDTO |
| `datastructures` | Manual BST and product sorting |
| `config` | Registration of data-structure beans |
| `exception` | Structured error responses |

Static files are under `src/main/resources/static/`: `index.html`, `css/style.css` and `js/app.js`.

## Entities and relationships

| Entity | Fields |
| --- | --- |
| Product | Generated Long id, String name, BigDecimal price, Integer stock |
| Customer | Generated Long id, String name, unique String email |
| Order | Generated Long id, LocalDate orderDate, Integer priorityLevel (1–10), customer, orderItems |
| OrderItem | Generated Long id, Integer quantity (at least 1), product, order |

Although the assignment specifies `double` for product prices, this implementation uses `BigDecimal` to represent decimal monetary values accurately and avoid binary floating-point rounding errors. Prices are mapped to a database column with precision 10 and scale 2, and compared using `BigDecimal.compareTo()` within the manual Insertion Sort algorithm. Using `compareTo()` compares two values; it does not delegate sorting to a built-in sorting algorithm. This is an intentional implementation choice that differs from the field type specified in the assignment.

Customer → Orders, Order → OrderItems and Product → OrderItems are one-to-many relationships. Each child has the corresponding many-to-one reference.

Integer wrappers allow explicit missing-value validation.

Creating an order resolves the customer and products from the database, converts request items into OrderItem entities, and persists the order and items in one transaction. Missing resources fail the request. The current implementation does not automatically reduce stock or reject quantities above available stock.

### JSON representation

Order responses include their items and each item's product. To prevent recursive JSON:
- Order does not serialize its customer back-reference.
- OrderItem does not serialize its order back-reference.
- Product does not serialize its inverse orderItems collection.

These serialization rules do not remove the database relationships. Customer responses can include their orders.

## Run locally

Use JDK 17 for consistency with CI, Maven and a reachable MySQL instance. The local configuration currently uses MySQL on port **3308** and HTTP on port **8083**. If MySQL listens on 3306 on your computer, override the datasource URL accordingly.

```bash
git clone https://github.com/feraszen/Warehouse-Inventory-Order-Priority-System.git
cd Warehouse-Inventory-Order-Priority-System
```

### Local MySQL credentials on Windows

From the project root in the VS Code UCRT64 terminal, run:

```bash
powershell.exe -NoProfile -File scripts/configure-local-mysql.ps1
```

Enter your existing MySQL username and password when prompted. Password input is hidden. The script creates `config/application-local.properties` on your computer and does not overwrite an existing local file. Spring imports it when launched from the project root. The file is excluded by `.gitignore`; never force-add it or include it in an uploaded ZIP. Java-properties Unicode escapes are an encoding, not encryption. Because this project is inside OneDrive, that local file may still sync through OneDrive; `.gitignore` only prevents normal Git tracking.

Then start normally:

```bash
mvn spring-boot:run
```

For manual setup, copy `config/application-local.properties.example` to `config/application-local.properties` and edit your credentials only in the ignored copy. The committed example contains placeholders, not a password.

Verify exclusion without printing credentials:

```bash
git check-ignore -v config/application-local.properties
git status --untracked-files=all
```

A database password was present in earlier commits. Removing it from the current configuration does not remove Git history. If it is still an active password, rotate it on your MySQL server and save the new value locally; this repository update does not change database accounts or other applications sharing that server.

### Alternative: environment variables

Set your own datasource credentials through environment variables. For the Windows UCRT64 / Bash terminal:

```bash
export SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3308/warehouse_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
export SPRING_DATASOURCE_USERNAME='your_mysql_user'
read -rsp "MySQL password: " SPRING_DATASOURCE_PASSWORD
export SPRING_DATASOURCE_PASSWORD
mvn spring-boot:run
```

The database user must have the required permissions; alternatively create `warehouse_db` beforehand. Environment variables override values in `application.properties`. The repository configuration has no embedded database password. Do not put real credentials in commits.

Open:
- Dashboard: http://localhost:8083/index.html
- API example: http://localhost:8083/products

To build and run the packaged application, with the same datasource environment:

```bash
mvn clean verify
java -jar target/warehouse-inventory-order-priority-system-1.0.0.jar
```

The dashboard uses the page's origin for API requests, so it follows the host and port used to open the application.

## REST endpoints

| Method | Path | Purpose |
| --- | --- | --- |
| GET | /products | List products |
| GET | /products/{id} | Get a product |
| POST | /products | Create a product |
| PUT | /products/{id} | Update a product |
| DELETE | /products/{id} | Delete a product |
| GET | /products/sorted?by=price | Ascending price sort |
| GET | /products/sorted?by=stock | Ascending stock sort |
| GET | /customers | List customers |
| GET | /customers/{id} | Get a customer |
| POST | /customers | Create a customer |
| PUT | /customers/{id} | Update a customer |
| DELETE | /customers/{id} | Delete a customer |
| POST | /orders | Create an order, optionally with items |
| GET | /orders | List orders |
| GET | /orders/{id} | Get an order |
| POST | /orders/add-to-priority-tree?orderId={id} | Insert an existing order into the BST |
| GET | /orders/priority/inorder | Orders in ascending priority order |
| GET | /orders/priority/highest | Highest numeric priority |
| GET | /orders/priority/lowest | Lowest numeric priority |

Successful creation returns 201; successful reads return 200; successful product/customer deletion returns 204. Request validation errors return 400. Missing resources normally return 404; the current priority-tree insertion service uses IllegalArgumentException for a missing order, which maps to 400. Duplicate database constraints, including a customer email already in use, return 409. Malformed/missing JSON, invalid parameter types and missing required query parameters return 400. Spring MVC statuses such as 404, 405 (with Allow header) and 415 are preserved. Unexpected 500 responses use a generic message; exception details are logged only on the server. Highest/lowest on an empty tree returns 404.

## Try the API in Postman or Bash

Use the actual IDs returned by creation; IDs are generated and are not guaranteed to start at 1 or remain consecutive.

### 1. Create a customer

```bash
curl -X POST http://localhost:8083/customers \
  -H "Content-Type: application/json" \
  -d '{"name":"Demo Customer","email":"demo@example.com"}'
```

Use a new email if that address already exists.

### 2. Create a product

```bash
curl -X POST http://localhost:8083/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Charger","price":27.50,"stock":5}'
```

Product response shape (IDs below are illustrative):

```json
{"id":1,"name":"Charger","price":27.50,"stock":5}
```

### 3. Create an order with an item

Replace both IDs with the values from steps 1 and 2:

```bash
curl -X POST http://localhost:8083/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId":1,"priorityLevel":5,"orderItems":[{"productId":1,"quantity":2}]}'
```

Illustrative response:

```json
{
  "id": 1,
  "orderDate": "2026-12-06",
  "priorityLevel": 5,
  "orderItems": [
    {
      "id": 1,
      "quantity": 2,
      "product": {"id": 1, "name": "Charger", "price": 27.50, "stock": 5}
    }
  ]
}
```

The date is assigned by the server when creating the order. Read it back with `GET /orders/{id}`. An omitted orderItems field defaults to an empty list; an explicitly null list, null items, missing product IDs or missing/non-positive quantities are rejected. The dashboard's current order form supplies customer ID and priority only; use Postman/API JSON to create orders with items.

### 4. Exercise BST and sorting

Replace orderId with an existing order's ID:

```bash
curl -X POST "http://localhost:8083/orders/add-to-priority-tree?orderId=1"
curl http://localhost:8083/orders/priority/inorder
curl http://localhost:8083/orders/priority/highest
curl http://localhost:8083/orders/priority/lowest
curl "http://localhost:8083/products/sorted?by=price"
curl "http://localhost:8083/products/sorted?by=stock"
```

Create several orders with different and duplicate priorities to demonstrate ordering.

## Algorithms and limitations

### Binary Search Tree

`OrderNode` contains an Order and left/right child references. Lower priorities go left; higher and equal priorities go right. Sending duplicates right is this project's design choice; the assignment asks for a consistent, explained choice.

- Inorder visits left → node → right and returns ascending priorities.
- Highest walks right; lowest walks left.
- Insert, search and min/max take O(h), where h is tree height; worst case is O(n).
- O(log n) behavior depends on tree shape and insertion assumptions and is not guaranteed.
- Traversal takes O(n).

The tree is an in-memory, unbalanced shared bean. It is not automatically populated on order creation, persisted or rebuilt on restart. Repeatedly adding the same order can insert it more than once. Concurrent modifications are not synchronized.

### Insertion Sort

The algorithm starts at index 1, shifts larger values right, and inserts each item into the sorted prefix. Price and stock sorting are manual, without built-in sorting calls. Equal values retain relative order.

Best time is O(n); average and worst time are O(n²). The sorting loop uses O(1) extra space, but this implementation copies the input list, so total additional space is **O(n)**. Descending methods exist internally; the documented HTTP sorting endpoints return ascending results.

See [THEORY_ANSWERS.md](THEORY_ANSWERS.md) for explanations, a worked example and the application-versus-database sorting discussion.

## Tests and verification

```bash
mvn clean verify
mvn test -Dtest=OrderItemsIntegrationTest
```

The verified run for the error-handling fixes at commit `9112a331254b2d2cb5613e2028a3ba890835367c` passed **94 Java tests** and **41 Postman/Newman assertions across 30 requests**, with no failures, and packaged the JAR on Spring Boot 3.5.16:
[GitHub Actions evidence](https://github.com/feraszen/Warehouse-Inventory-Order-Priority-System/actions/runs/47672185986).

The suite now contains **94 Java tests**; the Postman collection contains **30 requests and 41 assertions**. Consult each run's reports for its actual totals.

| Test class | Count | Scope |
| --- | ---: | --- |
| OrderBSTTest | 11 | Manual BST operations and edge cases |
| ProductSortServiceTest | 14 | Manual sorting, duplicates and input preservation |
| ProductServiceTest | 10 | Service behavior with repository mocks |
| OrderServiceTest | 8 | Order service behavior with repository mocks |
| ProductControllerTest | 9 | MockMvc controller slice with mocked service |
| OrderControllerTest | 10 | MockMvc controller slice with mocked services |
| ValidationTest | 19 | Validation constraints |
| OrderItemsIntegrationTest | 4 | Real service/JPA/H2 persistence and HTTP JSON |
| GlobalExceptionHandlerTest | 9 | Invalid requests, framework statuses and sanitized 500 responses |
| **Total** | **94** | |

The integration tests verify saved item quantities and foreign keys, separate GET requests, finite JSON through orders/products/customers, invalid nested input, and no partial order when a product is missing. H2 is configured by the integration test itself; a local MySQL server is not required for this suite.

Passing tests do not establish 100% code coverage, browser end-to-end coverage, or compatibility with every MySQL configuration. MySQL on the student's computer was not exercised by the H2 CI integration run.

## Postman API verification

The latest local Postman Runner screenshot supplied by the student on December 6, 2026 showed **41 passed assertions, 0 failed, 0 skipped and 0 errors** for the updated 30-request collection. It explicitly showed HTTP 400 for malformed JSON, a nonnumeric product ID and a missing sort parameter, and HTTP 409 for duplicate customer email. This is local verification reported through the screenshot, separate from the automated CI run.

The collection includes four regression checks for malformed JSON, nonnumeric IDs, a missing sort parameter and duplicate customer email. The earlier 26-request version passed 37 assertions; the latest local and CI checks cover the expanded collection.

The reusable collection is [postman/Warehouse-API.postman_collection.json](postman/Warehouse-API.postman_collection.json). Import it into Postman, start the local application, and run the entire collection in order. Its default baseUrl is `http://localhost:8083`. It creates one customer, three products, four orders with items and four BST insertions, and leaves those test records in the selected database.

The collection checks order-item persistence and retrieval, finite relationship JSON, ascending price/stock sorting, BST inorder with duplicate priorities, highest/lowest against the full traversal, and rejection of zero quantity or missing products. Existing tree data is allowed; the run should not share its database with concurrent collection executions.

GitHub Actions runs this same collection using **Newman 6.2.1 against an isolated MySQL 8.0 service** after the Java tests and JAR build. The CI database is temporary and does not access the student's local database. Failed Newman assertions or request errors fail the job. Actual request/assertion totals are calculated in the run summary; JSON, JUnit XML and application logs are saved in the `postman-api-reports` artifact for 30 days. The existing Java suite includes H2 integration tests; the API collection adds a separate MySQL-backed verification.

## GitHub Actions

`.github/workflows/maven.yml` runs on every push, pull request and manual dispatch. It uses Temurin Java 17 with Maven caching and executes:

```bash
mvn --batch-mode --no-transfer-progress clean verify
```

The run summary reports actual JUnit counts. Test reports are uploaded as `junit-reports` (30-day retention), including after test failures when reports exist. A successful build uploads `warehouse-application` (14-day retention). Build/test failures fail the job. This is CI with downloadable artifacts, not automatic deployment.

See [docs/GITHUB_WORKFLOW.md](docs/GITHUB_WORKFLOW.md) for regular commit/push instructions.

## Submission documentation

- [THEORY_ANSWERS.md](THEORY_ANSWERS.md): theory answers.
- [AI Usage Disclosure](#ai-usage-disclosure): disclosure included below.
- The demo video is submitted separately through **Microsoft Teams**. It demonstrates API requests in Postman, BST traversal and sorting results. The video is not stored in this repository; verify the upload in the Teams assignment before completing submission.

## Troubleshooting

- **Customer not found:** the order form's first field is an existing customer ID, not a new order ID.
- **VS Code shows missing Lombok-generated methods but Maven passes:** check Java extension conflicts. In the observed setup, the Oracle/NetBeans language server failed to initialize Lombok; using the Red Hat Java extension resolved the editor errors.
- **Generic dashboard failure message:** inspect the failed request's Network → Response for the server error.
- **MySQL connection failure:** confirm the datasource host, port, database permissions and environment variables.
- **Narrow dashboard layout:** docked developer tools reduce viewport width and trigger the responsive layout.

## AI Usage Disclosure

During the development of this project, AI tools (such as Gemini) were utilized strictly as a learning and productivity assistant in the following areas:

1. **Requirement Analysis & System Design:** Used AI to break down the project specifications and clarify best practices for JPA entity relationships (`Order`, `OrderItem`, `Product`, `Customer`).
2. **Debugging Starter Code:** Used AI to identify logical bugs in the provided `OrderBST` insertion/traversal methods and the `Insertion Sort` boundary conditions, ensuring I understood the root cause of each bug before implementing the fix.
3. **Unit Testing & Edge Cases:** Consulted AI to brainstorm edge cases (such as empty trees, duplicate priority levels, and invalid sorting parameters) for writing the JUnit tests.
4. **Documentation:** Assisted in structuring and proofreading the final Markdown documentation.

*Note: All generated suggestions were thoroughly reviewed, adapted, tested via Postman, and verified by me to ensure full understanding of the codebase.*

## Author

Feras Keyin — Semester 4 final solo project.

## Dashboard fixes and browser verification

See [docs/UI_VERIFICATION.md](docs/UI_VERIFICATION.md) for the corrected dark theme, modal lifecycle, search, validation messages, favicon and server-derived BST counter, with the scope of browser verification.
