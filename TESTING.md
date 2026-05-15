# EcoAdmin Testing Guide

This project implements a comprehensive testing strategy that covers all layers of the application, prioritizing a balance between isolation (unit tests) and realism (integration tests).

## Testing Pyramid Overview

### 1. Unit Tests (Service Layer)
- **Goal:** Test complex business logic (calculating totals, checking stock, throwing custom exceptions) without spinning up the Spring context or a database.
- **Tools:** JUnit 5, Mockito (`@ExtendWith(MockitoExtension.class)`)
- **Strategy:** Mock the repository layer using `@Mock` and inject them into the service using `@InjectMocks`. We test both successful paths and edge cases (e.g., `InsufficientStockException`, `ResourceNotFoundException`).

### 2. Controller Tests (Web Layer)
- **Goal:** Verify HTTP request routing, JSON parsing/serialization, status codes (`201 Created`, `200 OK`), and `@Valid` request body validation.
- **Tools:** Spring Boot `@WebMvcTest`, `MockMvc`
- **Strategy:** Only load the web layer. Mock the service layer with `@MockBean` so the database is never hit. Use `MockMvc` to fire HTTP requests and verify JSON payloads with `jsonPath`.

### 3. Repository Tests (Data Layer)
- **Goal:** Verify that custom JPQL and derived query methods retrieve the correct data.
- **Tools:** Spring Boot `@DataJpaTest`, H2 In-Memory Database
- **Strategy:** Save real records to an in-memory database during the "Arrange" phase, execute the custom query, and assert the results. Each test runs in an isolated, auto-rolling-back transaction to prevent test pollution.

### 4. Integration Tests (Concurrency & System)
- **Goal:** Test transaction boundaries, database rollbacks, and pessimistic locking during race conditions.
- **Tools:** Spring Boot `@SpringBootTest`, `CountDownLatch`, `AtomicInteger`
- **Strategy:** Run the full Spring context. We specifically disable test-level transactions (`@Transactional(propagation = Propagation.NOT_SUPPORTED)`) when testing concurrency to allow multiple threads to execute independent transactions against the database. This proves that features like `@Lock(LockModeType.PESSIMISTIC_WRITE)` successfully prevent overselling items under heavy load.

## How to Run Tests

Run the full test suite using Maven:

```bash
./mvnw test
```

To run a specific test class:

```bash
./mvnw test -Dtest=OrderIntegrationTest
```
