---
name: spring-boot-general-entity
user-invocable: true
description: "Generate a Spring Boot JPA entity, repository, DTOs, service, and REST controller with validation and snake_case database naming conventions."
---

# Spring Boot General Entity Skill

## Use when

- You need a new Spring Boot domain entity and supporting layers.
- You want consistent JPA, DTO, service, and REST controller scaffolding.
- You want database naming conventions enforced for snake_case table/column names.

## What this skill generates

1. JPA entity class with:
   - `@Entity`
   - `@Table(name = "snake_case_name")`
   - `@Id`
   - `@GeneratedValue(strategy = GenerationType.IDENTITY)`
   - Lombok annotations: `@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`
2. Spring Data repository extending `JpaRepository`.
3. DTO classes:
   - `[EntityName]Request` for create/update operations
   - `[EntityName]Response` for API responses
4. Service interface and implementation with CRUD methods.
5. REST controller with standard endpoints:
   - `GET /entities`
   - `GET /entities/{id}`
   - `POST /entities`
   - `PUT /entities/{id}`
   - `DELETE /entities/{id}`
6. Bean Validation annotations on request DTOs:
   - `@NotNull`, `@NotBlank`, `@Size`, `@Email`, `@Positive`, etc.

## Database naming conventions

- Entity fields use `camelCase` in Java.
- Table and column names use `snake_case`.
- Use `@Column(name = "column_name")` when the Java field name differs from the database column.

## Example prompt

`/spring-boot-general-entity Generate an entity named InvoiceItem with fields: description(String, not blank), quantity(Integer, positive), unitPrice(BigDecimal, positive), invoiceId(Long, not null)`

## Notes

- Keep entities in `src/main/java/com/example/invoiceing/model` or `entity`.
- Keep repositories in `repository`, DTOs in `dto`, services in `service`, and controllers in `controller`.
- Prefer constructor injection in services and controllers.
