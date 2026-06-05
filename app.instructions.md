# Invoiceing App Instruction File

## Purpose

This instruction file defines the coding standards, best practices, and security principles for the Invoiceing application. Follow these rules when implementing new features, refactoring existing code, or reviewing pull requests.

## Java Best Practices

- Use Java 17+ language features idiomatically, but avoid premature optimization or overly complex constructs.
- Follow standard Java naming conventions: `PascalCase` for classes, `camelCase` for methods and variables, `UPPER_SNAKE_CASE` for constants.
- Keep classes small and focused. Each class should have a single responsibility.
- Prefer immutable objects where possible. Use `final` for fields and local variables when values do not change.
- Encapsulate state with private fields and expose behavior through methods.
- Favor composition over inheritance.
- Apply SOLID principles:
  - Single Responsibility: one reason to change per class.
  - Open/Closed: classes should be open to extension, closed for modification.
  - Liskov Substitution: subclasses must behave as their parent contracts.
  - Interface Segregation: keep interfaces small and specific.
  - Dependency Inversion: depend on abstractions, not concrete implementations.
- Use meaningful variable and method names. Avoid abbreviations unless they are well-known.
- Prefer `Optional<T>` for nullable return values instead of returning `null` when appropriate.
- Keep methods short and clear. If a method exceeds 20-25 lines, consider refactoring.
- Handle checked exceptions where recovery is possible; otherwise wrap them in custom runtime exceptions with context.
- Avoid empty catch blocks and broad exception swallowing.
- Use the Stream API and functional operations for collection processing only when they improve readability.
- Avoid mutable static state and global variables.
- Write unit tests for business logic and edge cases.

## Spring Boot Standards

- Follow standard project structure:
  - `com.example.invoiceing` root package
  - `controller` for REST controllers
  - `service` for business logic
  - `repository` for Spring Data interfaces
  - `model` or `entity` for JPA entities
  - `dto` for request/response payloads
  - `config` for application configuration classes
  - `exception` for custom exceptions and handlers
- Keep the `@SpringBootApplication` class minimal. Use it only to bootstrap the application.
- Prefer constructor injection for Spring beans. Avoid field injection.
- Use `@Service` for business services, `@Repository` for persistence components, and `@RestController` for REST APIs.
- Keep controllers thin. Controllers should validate inputs, delegate to services, and return responses.
- Validate incoming request data with Bean Validation annotations (`@NotNull`, `@NotBlank`, `@Size`, `@Email`, `@Positive`, etc.) and `@Valid` on controller method parameters.
- Separate domain entities from API payloads using DTOs. Do not expose JPA entities directly in controller responses.
- Use `@Transactional` on service methods that modify data. Keep transactions at the service layer.
- Configure `application.properties` or `application.yml` with environment-specific properties and avoid hardcoding secrets.
- Use Spring Profiles (`default`, `dev`, `prod`, `test`) for environment-specific configuration.
- Implement global exception handling with `@ControllerAdvice` and return html page with proper error messages and status code .
- Return appropriate HTTP status codes: `200` for success, `201` for created, `204` for no content, `400` for validation errors, `401` for unauthorized, `403` for forbidden, `404` for not found, `500` for server errors.
- Keep API endpoints RESTful and resource-based.
- Document any public API with clear request/response examples in controller JavaDocs or README documentation.
- Avoid using Lombok unless the team has agreed and all generated code remains readable; if used, prefer explicit constructors and `@Builder` only where helpful.

## Security Principles

- Use Spring Security for authentication and authorization.
- Configure password encoding with `PasswordEncoder` and never store plaintext passwords.
- Apply the principle of least privilege. Grant only required roles and authorities.
- Protect all endpoints by default, and explicitly permit only public endpoints such as login and registration.
- Validate and sanitize all user input.
- Use CSRF protection for browser-based endpoints and disable only for stateless APIs where appropriate.
- Configure secure HTTP headers using Spring Security defaults or custom header configuration.
- Do not expose stack traces, internal errors, or sensitive information in API responses.
- Use HTTPS/TLS in production and do not hardcode certificates or credentials in source code.
- Store secrets outside source control, using environment variables or secure vaults.
- Use CORS configuration that is as restrictive as possible for browser-based clients.
- Protect endpoints against brute-force attacks by limiting login attempts and using account lockout logic when appropriate.
- Avoid exposing internal implementation details through error messages or API responses.

## Code Quality and Review

- Write clean, readable code with consistent formatting.
- Keep commit messages focused and descriptive.
- Add meaningful unit and integration tests for new features.
- Refactor when code is duplicated or overly complex.
- Use logging with SLF4J and avoid `System.out`/`System.err` in production code.
- Prefer explicit test coverage for critical paths, security checks, and validation.
- Maintain a consistent indentation style and line length that fits the team’s editor settings.

## When Changing the App

- Preserve existing behavior unless the change explicitly fixes a bug or adds a feature.
- Update documentation and tests to reflect new behavior.
- Review security settings whenever authentication, authorization, or data access changes.
- Keep configuration flexible and environment-agnostic.

- After any code change: always compile and run the application locally before committing or opening a PR. This helps catch compile-time and runtime configuration issues early. A minimal verification workflow:
  - Compile: `mvn -DskipTests compile`
  - Run: `mvn -DskipTests spring-boot:run` (or run with profile: `mvn -DskipTests spring-boot:run -Dspring-boot.run.profiles=dev`)
  - Run a few smoke calls against critical endpoints and fix failures before pushing changes.
  - If using an IDE, run the same compile and a local run there as additional verification.

## Developer Mode (recommended)

Use Spring profiles to enable developer-friendly settings without affecting production. Create `src/main/resources/application-dev.properties` and enable it with `-Dspring.profiles.active=dev` or by setting `spring.profiles.active=dev` locally.

Suggested `application-dev.properties` values (only for local development):

- `spring.profiles.active=dev`
- `spring.thymeleaf.cache=false`
- `logging.level.root=DEBUG`
- `spring.jpa.show-sql=true`
- `spring.jpa.properties.hibernate.format_sql=true`
- `spring.jpa.hibernate.ddl-auto=update` # or create-drop for disposable dev DBs
- `spring.datasource.hikari.maximum-pool-size=5`

Only enable these settings on developer machines or CI test jobs. Do NOT commit production secrets or enable verbose logging in production.

## Summary

Use this document as the authoritative guide for implementing functionality in the Invoiceing application. Apply Java fundamentals, Spring Boot standards, and security rules consistently to keep the codebase maintainable, secure, and easy to understand.
