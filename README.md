# EcoAdmin

EcoAdmin is a robust, production-ready backend REST API for managing an e-commerce platform. It handles user management, product inventory, and complex order processing with a strong emphasis on data consistency and concurrency control.

## Why I Built This
This project was built to master the complexities of modern backend architecture, specifically focusing on transactional integrity, advanced Spring Boot features, and mitigating real-world e-commerce problems (like race conditions during inventory checkout). 

## Tech Stack
- **Language:** Java 21
- **Framework:** Spring Boot 3.x (Spring Web, Spring Data JPA, Spring Validation)
- **Database:** PostgreSQL (Production) / H2 (Testing)
- **Testing:** JUnit 5, Mockito, MockMvc, Spring Boot Test
- **Containerization:** Docker & Docker Compose

## Architecture & Design Decisions

What separates this project from a standard CRUD API are the architectural choices made to ensure enterprise-level stability:

1. **Pessimistic Locking (`@Lock(LockModeType.PESSIMISTIC_WRITE)`)**
   - *The Problem:* If two users try to buy the last laptop at the exact same millisecond, a race condition occurs, resulting in "overselling" (negative stock).
   - *The Solution:* Implemented a pessimistic database lock on the Product row during checkout. This forces concurrent transactions to wait their turn, mathematically guaranteeing stock never falls below zero. Proved via multi-threaded integration tests.

2. **Strict DTO Pattern (Data Transfer Objects)**
   - *The Problem:* Exposing raw database Entities to the frontend leaks sensitive data (like passwords or internal IDs) and tightly couples the database schema to the API contract.
   - *The Solution:* Implemented Java Records as DTOs (e.g., `CreateOrderDTO`, `ProductDTO`). This provides immutability, removes boilerplate, and ensures the API payload is exactly what the client expects.

3. **Global Exception Handling (`@ControllerAdvice`)**
   - *The Problem:* Uncaught exceptions return ugly stack traces and `500 Internal Server Error` to the client.
   - *The Solution:* A centralized `GlobalExceptionHandler` intercepts custom exceptions (e.g., `InsufficientStockException`, `ResourceNotFoundException`) and formats them into clean, predictable JSON responses with correct HTTP status codes (400, 404).

4. **Transactional Rollbacks**
   - Using `@Transactional` on the Service layer ensures that if an order partially processes (e.g., product A has stock, but product B throws `InsufficientStockException`), the entire transaction aborts. No money is charged, and product A's stock is safely restored.

## How to Run Locally

### 1. Set Up Environment Variables
Before running the application (Docker **or** Maven), create a `.env` file from the provided template:
```bash
cp .env.example .env
```
Then open `.env` and fill in your database password. The `.env` file is **gitignored** and will never be committed.

### 2a. Using Docker (Recommended)
Spin up the entire application and PostgreSQL database with one command:
```bash
docker compose up --build
```
The API will be available at `http://localhost:8080`.

### 2b. Using Maven (Local PostgreSQL required)
1. Ensure you have a PostgreSQL database running locally.
2. Make sure your `.env` values match your local PostgreSQL setup (or set the `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` environment variables directly).
3. Run the app:
```bash
./mvnw spring-boot:run
```

## Testing Strategy
EcoAdmin features a robust testing pyramid covering Unit, Controller, Repository, and Concurrency Integration tests.
**[Read the full Testing Strategy here](TESTING.md)**.

## Core API Endpoints

### Products
- `GET /products` - Retrieve all products (supports `?name=` filtering)
- `GET /products/{id}` - Retrieve a single product
- `POST /products` - Create a new product
- `PUT /products/{id}` - Full update of a product
- `PATCH /products/{id}` - Partial update of a product
- `DELETE /products/{id}` - Delete a product
- `GET /products/lower?threshold={val}` - Find products with low stock

### Orders
- `GET /order` - Retrieve all orders
- `GET /order/optimized` - Retrieve all orders (with JOIN FETCH)
- `GET /order/{id}` - Retrieve a single order
- `POST /order` - Process a new order (decreases stock securely)
- `PATCH /order/{id}/cancel` - Cancel an order (restores stock)
- `GET /order/report/high-value?threshold={val}` - Find high-value orders

### Users
- `GET /users` - Retrieve all users
- `POST /users` - Register a new user
- `GET /users/{userId}/orders` - Retrieve a user's orders
- `DELETE /users/{id}` - Delete a user
- `GET /users/report/revenue` - Get total revenue generated per user

## Next Steps / What I'd Do Differently
- **Security:** Implement Spring Security with JWT tokens to secure endpoints (e.g., only Admins can create products, Users can only view their own orders).
- **Pagination:** Implement Spring Data `Pageable` on the `GET` endpoints to handle thousands of records efficiently.
- **Caching:** Add Redis caching to the `GET /products` endpoint to reduce database load for highly requested items.
