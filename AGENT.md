# Modern Invoicing Spring Boot Application - Agent Guide

## Project Overview

A modern, RESTful invoicing application built with Spring Boot 3.x, featuring complete CRUD operations for managing invoices, customers, and invoice items with MySQL persistence.

---

## Technology Stack

- **Language**: Java 17+
- **Framework**: Spring Boot 3.x
- **Database**: MySQL 8.0+
- **ORM**: JPA/Hibernate
- **Build Tool**: Maven/Gradle (via Spring Initializr)
- **API Style**: RESTful with JSON
- **Utilities**: Lombok (boilerplate reduction), Validation (Bean Validation)

---

## Project Setup

### Dependencies (from Spring Initializr)

```
- Spring Web
- Spring Data JPA
- MySQL Driver
- Lombok
- Validation (spring-boot-starter-validation)
```

### Database

- MySQL 8.0+ (configure `application.properties` or `application.yml`)
- JPA auto-ddl can be set to `create-drop`, `update`, or `validate` based on environment

---

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/invoicing/
│   │       ├── InvoicingApplication.java          # Spring Boot main class
│   │       │
│   │       ├── entity/                            # JPA Entities
│   │       │   ├── Invoice.java
│   │       │   ├── InvoiceItem.java
│   │       │   └── Customer.java
│   │       │
│   │       ├── dto/                               # Request/Response DTOs
│   │       │   ├── InvoiceRequest.java
│   │       │   ├── InvoiceResponse.java
│   │       │   ├── InvoiceItemDTO.java
│   │       │   ├── CustomerDTO.java
│   │       │   └── ApiResponse.java               # Unified response wrapper
│   │       │
│   │       ├── repository/                        # Spring Data JPA Repositories
│   │       │   ├── InvoiceRepository.java
│   │       │   ├── InvoiceItemRepository.java
│   │       │   └── CustomerRepository.java
│   │       │
│   │       ├── service/                           # Business Logic Layer
│   │       │   ├── InvoiceService.java
│   │       │   ├── InvoiceItemService.java
│   │       │   ├── CustomerService.java
│   │       │   └── PdfExportService.java          # Optional: PDF generation
│   │       │
│   │       ├── controller/                        # REST Controllers
│   │       │   ├── InvoiceController.java
│   │       │   ├── CustomerController.java
│   │       │   └── HealthController.java          # Health check endpoint
│   │       │
│   │       ├── exception/                         # Exception Handling
│   │       │   ├── GlobalExceptionHandler.java    # @ControllerAdvice
│   │       │   ├── ResourceNotFoundException.java
│   │       │   ├── InvalidInvoiceException.java
│   │       │   └── ApiErrorResponse.java
│   │       │
│   │       └── config/                            # Configuration classes
│   │           └── ModelMapperConfig.java         # Optional: DTO mapping
│   │
│   └── resources/
│       ├── application.properties                 # or application.yml
│       └── sql/                                   # Optional: schema, test data
│           └── schema.sql
│
└── test/
    └── java/
        └── com/invoicing/
            ├── controller/
            ├── service/
            └── repository/
```

---

## Core Entity Models

### Invoice Entity

```java
@Entity
@Table(name = "invoices")
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String invoiceNumber;                  // e.g., "INV-001"

    private LocalDate invoiceDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceItem> items = new ArrayList<>();

    @Column(precision = 10, scale = 2)
    private BigDecimal subtotal;                   // Sum of item totals

    @Column(precision = 10, scale = 2)
    private BigDecimal tax;                        // GST or other tax

    @Column(precision = 10, scale = 2)
    private BigDecimal total;                      // subtotal + tax

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;                  // DRAFT, SENT, PAID, OVERDUE

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

enum InvoiceStatus {
    DRAFT, SENT, PAID, OVERDUE
}
```

### InvoiceItem Entity

```java
@Entity
@Table(name = "invoice_items")
public class InvoiceItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    private String description;

    @Min(1)
    private Integer quantity;

    @Column(precision = 10, scale = 2)
    @DecimalMin("0.01")
    private BigDecimal unitPrice;

    @Column(precision = 10, scale = 2)
    private BigDecimal total;                      // quantity * unitPrice
}
```

### Customer Entity

```java
@Entity
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @Email
    private String email;

    private String phone;

    private String address;

    @Column(unique = true)
    private String gstIN;                          // GST Identification Number

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.REMOVE)
    private List<Invoice> invoices = new ArrayList<>();
}
```

---

## API Conventions

### Base Path

```
/api/v1/invoices      - Invoice endpoints
/api/v1/customers     - Customer endpoints
```

### Standard CRUD Operations

#### Invoices

- `GET /api/v1/invoices` - List all invoices (with pagination)
- `GET /api/v1/invoices/{id}` - Get single invoice
- `POST /api/v1/invoices` - Create new invoice
- `PUT /api/v1/invoices/{id}` - Update invoice
- `DELETE /api/v1/invoices/{id}` - Delete invoice
- `PATCH /api/v1/invoices/{id}/status` - Update invoice status
- `GET /api/v1/invoices/{id}/pdf` - Download as PDF (optional)

#### Customers

- `GET /api/v1/customers` - List all customers (with pagination)
- `GET /api/v1/customers/{id}` - Get single customer
- `POST /api/v1/customers` - Create new customer
- `PUT /api/v1/customers/{id}` - Update customer
- `DELETE /api/v1/customers/{id}` - Delete customer

### Response Format

**Success Response:**

```json
{
  "status": "success",
  "code": 200,
  "data": {
    "id": 1,
    "invoiceNumber": "INV-001",
    ...
  },
  "message": "Invoice retrieved successfully",
  "timestamp": "2026-06-04T16:28:23Z"
}
```

**List Response:**

```json
{
  "status": "success",
  "code": 200,
  "data": [
    { "id": 1, ... },
    { "id": 2, ... }
  ],
  "pagination": {
    "page": 1,
    "pageSize": 20,
    "totalElements": 50,
    "totalPages": 3
  },
  "message": "Invoices retrieved successfully",
  "timestamp": "2026-06-04T16:28:23Z"
}
```

**Error Response:**

```json
{
  "status": "error",
  "code": 404,
  "message": "Invoice not found with ID: 999",
  "errors": [
    {
      "field": "invoiceNumber",
      "message": "Invoice number must be unique"
    }
  ],
  "timestamp": "2026-06-04T16:28:23Z"
}
```

---

## Coding Standards & Best Practices

### Annotations & Lombok

- Use `@Data`, `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor` from Lombok
- Use `@Slf4j` for logging
- Never use `@Data` on entities with relationships; use individual annotations instead

### Entity Guidelines

- Always include `@Id` with `@GeneratedValue(strategy = GenerationType.IDENTITY)`
- Use `BigDecimal` for monetary values (never float/double)
- Use `LocalDate` for dates, `LocalDateTime` for timestamps
- Include `createdAt` and `updatedAt` timestamp fields
- Implement proper cascading (CascadeType.ALL, orphanRemoval for children)
- Use FetchType.LAZY for relationships to avoid N+1 queries

### DTO Pattern

- **Never expose JPA entities in API responses**
- Create separate request (InvoiceRequest) and response (InvoiceResponse) DTOs
- Use `@Valid` in controller methods for validation
- Use `@NotNull`, `@NotBlank`, `@Email`, `@Min`, `@DecimalMin` annotations
- Map between entities and DTOs in service layer (use ModelMapper or manual mapping)

### Service Layer

- Encapsulate all business logic in services
- Inject repositories with `@Autowired` or constructor injection (preferred)
- Throw custom exceptions for error handling
- Implement transactional methods with `@Transactional`
- Calculate derived fields (e.g., invoice total) in service before persisting

### Repository Layer

- Extend `JpaRepository<Entity, ID>`
- Add custom query methods using `@Query` if needed
- Use method naming conventions: `findBy...`, `existsBy...`, `deleteBy...`
- No business logic in repositories

### Controller Layer

- Use `@RestController` and `@RequestMapping`
- All endpoints return `ResponseEntity<ApiResponse<?>>`
- Use appropriate HTTP status codes (200, 201, 400, 404, 500)
- Validate input with `@Valid` on request parameters
- Document endpoints with Swagger/Springdoc-openapi annotations (optional)

### Exception Handling

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(new ApiErrorResponse("error", 404, ex.getMessage(), LocalDateTime.now()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        // Return detailed validation errors
    }
}
```

### Validation

- Use Bean Validation annotations on DTOs: `@NotNull`, `@NotBlank`, `@Email`, `@Min`, `@DecimalMin`, etc.
- Use `@Valid` in controller method parameters
- Create custom validators for complex business rules
  -Username: 3-50 chars
  -Password: 3-50 chars

### Database Configuration

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/invoicing_db
spring.datasource.username=root
spring.datasource.password=password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.properties.hibernate.format_sql=true
```

---

## Development Workflow

### 1. **Create Project**

- Use Spring Initializr with specified dependencies
- Set Java 17, Spring Boot 3.x
- Choose Maven or Gradle

### 2. **Database Setup**

- Create MySQL database: `CREATE DATABASE invoicing_db;`
- Configure connection in `application.properties`

### 3. **Implement in Order**

- Entities (Invoice, Customer, InvoiceItem)
- Repositories
- DTOs and validation
- Services (business logic)
- Controllers (API endpoints)
- Global exception handler
- Unit/Integration tests

### 4. **Testing**

- Use `@DataJpaTest` for repository tests
- Use `@WebMvcTest` for controller tests
- Use `@SpringBootTest` for integration tests
- Write tests for happy path and edge cases

### 5. **Documentation**

- Add Javadoc for public methods
- Document API endpoints (Swagger optional)
- Maintain README with setup instructions

---

## Common Requirements

### Invoice Management

- Auto-generate invoiceNumber (e.g., "INV-" + timestamp or sequence)
- Calculate totals: subtotal = sum(items), total = subtotal + tax
- Support status transitions: DRAFT → SENT → PAID or OVERDUE
- Prevent modification of paid invoices

### Customer Management

- Ensure unique GSTIN
- Validate email format
- Support filtering/searching by name or email

### Validations

- Invoice must have at least one item
- All monetary values must be positive
- Invoice date cannot be in future
- Customer must exist before creating invoice
- Cannot delete invoice with PAID status

---

## Optional Enhancements

- PDF export of invoices
- Email notifications
- Search and filtering (by date range, customer, status)
- Payment tracking
- Audit logging
- API documentation with Swagger/Springdoc

---

## Key Commands

```bash
# Build project
mvn clean install

# Run application
mvn spring-boot:run

# Run tests
mvn test

# Generate project
# Visit https://start.spring.io and download with specified dependencies
```

---

## References

- Spring Boot Documentation: https://spring.io/projects/spring-boot
- Spring Data JPA: https://spring.io/projects/spring-data-jpa
- Lombok: https://projectlombok.org/
- Bean Validation: https://beanvalidation.org/
