# Transaction Management Demo - Flight Booking System

## Overview

This project demonstrates **how concurrent transactions are handled to maintain data consistency and integrity** in a flight booking system. It showcases practical implementations of transaction isolation levels and locking strategies to prevent race conditions and ensure data reliability in high-concurrency scenarios.

## Purpose

The primary goal of this project is to illustrate:

- **Transaction Isolation Levels**: Understanding different isolation levels and their impact on concurrent operations
- **Locking Strategies**: Implementing pessimistic and optimistic locking to prevent data conflicts
- **Race Condition Prevention**: Ensuring data consistency when multiple users book seats simultaneously
- **Concurrency Control**: Managing concurrent access to shared resources (flight seats)

## Table of Contents

- [Project Architecture](#project-architecture)
- [Key Concepts](#key-concepts)
- [Transaction Isolation Levels](#transaction-isolation-levels)
- [Locking Strategies](#locking-strategies)
- [Database Schema](#database-schema)
- [Setup Instructions](#setup-instructions)
- [Testing Concurrent Transactions](#testing-concurrent-transactions)
- [API Endpoints](#api-endpoints)
- [Technologies Used](#technologies-used)

## Project Architecture

```
┌─────────────────────────────────────┐
│   FlightBookingController           │  ← REST API Layer
│   (HTTP Endpoints)                  │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│   FlightInventoryService            │  ← Business Logic + Transaction Management
│   (@Transactional)                  │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│   FlightInventoryRepository         │  ← Data Access Layer + Locking
│   (@Lock annotations)               │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│   PostgreSQL Database               │  ← Persistent Storage
└─────────────────────────────────────┘
```

## Key Concepts

### What is a Race Condition?

A **race condition** occurs when multiple threads/processes access shared data concurrently, and the final outcome depends on the timing of their execution.

**Example without proper locking:**
```
Flight has 5 available seats

Thread 1: Read available seats → 5
Thread 2: Read available seats → 5  (reads before Thread 1 updates)
Thread 1: Books 3 seats → Updates to 2 available
Thread 2: Books 3 seats → Updates to 2 available (WRONG! Should be -1)

Result: 6 seats booked when only 5 were available! 🚨
```

### How This Project Prevents Race Conditions

This project uses **Pessimistic Locking** to prevent race conditions:

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<FlightInventory> findById(Long id);
```

**With pessimistic locking:**
```
Flight has 5 available seats

Thread 1: Acquires lock → Reads 5 seats → Books 3 → Updates to 2 → Releases lock
Thread 2: Waits for lock → Acquires lock → Reads 2 seats → Books 3 → ERROR: Not enough seats ✓

Result: Only 3 seats booked, Thread 2 gets proper error message
```

## Transaction Isolation Levels

This project uses **READ_COMMITTED** isolation level:

```java
@Transactional(isolation = Isolation.READ_COMMITTED)
public FlightInventory bookSeats(Long flightId, int seatsToBook) {
    // Business logic
}
```

### Isolation Levels Comparison

| Isolation Level | Dirty Read | Non-Repeatable Read | Phantom Read | Performance |
|----------------|------------|---------------------|--------------|-------------|
| READ_UNCOMMITTED | ✗ Allowed | ✗ Allowed | ✗ Allowed | Highest |
| READ_COMMITTED | ✓ Prevented | ✗ Allowed | ✗ Allowed | High |
| REPEATABLE_READ | ✓ Prevented | ✓ Prevented | ✗ Allowed | Medium |
| SERIALIZABLE | ✓ Prevented | ✓ Prevented | ✓ Prevented | Lowest |

**Why READ_COMMITTED?**
- Prevents dirty reads (reading uncommitted data)
- Good balance between consistency and performance
- Suitable for flight booking where we need committed data only

## Locking Strategies

### 1. Pessimistic Locking (Used in This Project)

**When to Use:**
- High contention scenarios (many concurrent bookings)
- Write-heavy operations
- When conflicts are common

**Implementation:**
```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<FlightInventory> findById(Long id);
```

**Advantages:**
- ✓ Prevents conflicts upfront
- ✓ No retry logic needed
- ✓ Guaranteed data consistency
- ✓ Ideal for high-concurrency scenarios

**Disadvantages:**
- ✗ Lower throughput (threads wait for locks)
- ✗ Potential deadlocks if not managed properly

### 2. Optimistic Locking (Alternative Approach)

**When to Use:**
- Low contention scenarios
- Read-heavy operations
- When conflicts are rare

**Implementation:**
```java
@Entity
public class FlightInventory {
    @Version
    private Integer version;
    // ... other fields
}
```

**Advantages:**
- ✓ Higher throughput
- ✓ No blocking
- ✓ Better for read-heavy workloads

**Disadvantages:**
- ✗ Requires retry logic
- ✗ Transaction failures on conflicts
- ✗ Not suitable for high-contention scenarios

### Comparison Table

| Aspect | Pessimistic Locking | Optimistic Locking |
|--------|--------------------|--------------------|
| **Lock Type** | Exclusive (prevents reads/writes) | Version check at commit |
| **Concurrency** | Low (one at a time) | High (multiple readers/writers) |
| **Conflict Detection** | Immediate (blocks) | At commit time (exception) |
| **Best For** | High contention | Low contention |
| **Retry Needed** | No | Yes |

## Database Schema

### Flight Inventory Table

```sql
CREATE TABLE flight_inventory (
    id BIGSERIAL PRIMARY KEY,
    origin VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    date DATE NOT NULL,
    total_seats INTEGER NOT NULL,
    booked_seats INTEGER NOT NULL DEFAULT 0,
    last_update_ts TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_booked_seats CHECK (booked_seats >= 0 AND booked_seats <= total_seats)
);
```

**Key Features:**
- `last_update_ts`: Auto-updated timestamp for tracking changes
- **Constraint**: Ensures booked seats never exceed total seats
- **Indexes**: On route and date for faster searches

### Auto-Update Timestamp Trigger

```sql
CREATE OR REPLACE FUNCTION update_last_update_ts()
RETURNS TRIGGER AS $$
BEGIN
    NEW.last_update_ts = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER set_last_update_ts
    BEFORE UPDATE ON flight_inventory
    FOR EACH ROW
    EXECUTE FUNCTION update_last_update_ts();
```

## Setup Instructions

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker (for PostgreSQL)
- PostgreSQL 14+

### 1. Start PostgreSQL Database

```bash
docker run --name postgres-flight \
  -e POSTGRES_DB=flightdb \
  -e POSTGRES_USER=flightuser \
  -e POSTGRES_PASSWORD=flightpass \
  -p 5432:5432 \
  -d postgres:14
```

### 2. Configure Application

Update `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/flightdb
spring.datasource.username=flightuser
spring.datasource.password=flightpass
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=none
spring.sql.init.mode=always
```

### 3. Build and Run

```bash
# Build the project
./mvnw clean package

# Run the application
./mvnw spring-boot:run

# Or run the JAR
java -jar target/transaction-mgmt-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

## Testing Concurrent Transactions

### Using the Integration Test

The project includes an integration test that sends **10 parallel requests** asynchronously:

```java
@Test
public void testBookFlight() {
    // Creates 10 concurrent async HTTP requests
    // Each tries to book 2 seats on the same flight
    // Demonstrates how pessimistic locking prevents overbooking
}
```

**Run the test:**
```bash
./mvnw test -Dtest=IntegrationTest#testBookFlight
```

### Manual Testing with cURL

**1. Create a flight:**
```bash
curl -X POST http://localhost:8080/api/flights \
  -H "Content-Type: application/json" \
  -d '{
    "origin": "JFK",
    "destination": "LAX",
    "date": "2026-03-15",
    "totalSeats": 10,
    "bookedSeats": 6
  }'
```

**2. Book seats (simulate concurrent requests):**
```bash
# Terminal 1
curl -X POST http://localhost:8080/api/flights/1/book \
  -H "Content-Type: application/json" \
  -d '{"seats": 2}'

# Terminal 2 (at the same time)
curl -X POST http://localhost:8080/api/flights/1/book \
  -H "Content-Type: application/json" \
  -d '{"seats": 2}'
```

**Expected behavior:**
- With pessimistic locking: One succeeds, the other either succeeds or fails with "not enough seats"
- Data consistency is maintained - total booked seats never exceed total seats

## API Endpoints

### Flight Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/flights` | Get all flights |
| GET | `/api/flights/{id}` | Get flight by ID |
| GET | `/api/flights/search?origin=JFK&destination=LAX` | Search by route |
| GET | `/api/flights/search/by-date?date=2026-03-15` | Search by date |
| GET | `/api/flights/{id}/available-seats` | Get available seats |
| POST | `/api/flights` | Create new flight |
| PUT | `/api/flights/{id}` | Update flight |
| DELETE | `/api/flights/{id}` | Delete flight |

### Booking Operations

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| POST | `/api/flights/{id}/book` | Book seats | `{"seats": 2}` |
| POST | `/api/flights/{id}/cancel` | Cancel booking | `{"seats": 1}` |

### Example Responses

**Success:**
```json
{
  "id": 1,
  "origin": "JFK",
  "destination": "LAX",
  "date": "2026-03-15",
  "totalSeats": 10,
  "bookedSeats": 8,
  "lastUpdateTs": "2026-02-07T10:30:00"
}
```

**Error (Overbooking prevented):**
```json
{
  "error": "Not enough seats available. Available: 2, Requested: 5"
}
```

## Technologies Used

### Backend
- **Spring Boot 3.4.2** - Application framework
- **Spring Data JPA** - Data persistence
- **Hibernate** - ORM
- **Spring Retry** - Retry mechanisms (optional)

### Database
- **PostgreSQL 14+** - Relational database
- **Flyway/SQL Scripts** - Database migration

### Transaction Management
- **@Transactional** - Declarative transaction management
- **@Lock** - JPA locking annotations
- **Isolation Levels** - READ_COMMITTED

### Testing
- **JUnit 5** - Unit testing
- **Java HTTP Client** - Async HTTP requests
- **CompletableFuture** - Async operations

### Build Tools
- **Maven** - Dependency management
- **Lombok** - Reduce boilerplate code

## Project Structure

```
transaction-mgmt/
├── src/
│   ├── main/
│   │   ├── java/com/learning/
│   │   │   ├── TransactionMgmtApplication.java
│   │   │   ├── controllers/
│   │   │   │   └── FlightBookingController.java
│   │   │   ├── domain/
│   │   │   │   └── FlightInventory.java
│   │   │   ├── repositories/
│   │   │   │   └── FlightInventoryRepository.java
│   │   │   └── services/
│   │   │       └── FlightInventoryService.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── schema.sql
│   │       └── data.sql
│   └── test/
│       └── java/com/learning/
│           └── IntegrationTest.java
├── pom.xml
└── README.md
```

## Key Learnings

### 1. **Pessimistic Locking Prevents Overbooking**
   - Acquires database locks to ensure exclusive access
   - Other transactions wait until lock is released
   - Best for high-concurrency scenarios

### 2. **Transaction Isolation Matters**
   - READ_COMMITTED prevents dirty reads
   - Balances consistency with performance
   - Choose based on your use case

### 3. **Database Constraints Provide Safety Net**
   - `CHECK` constraints prevent invalid data
   - Triggers automate timestamp updates
   - Multiple layers of data protection

### 4. **Async Testing Reveals Race Conditions**
   - CompletableFuture enables true parallel execution
   - Integration tests simulate real-world scenarios
   - Helps validate transaction handling

## Common Issues and Solutions

### Issue: Optimistic Lock Exception After Retry
**Solution:** Use pessimistic locking for high-contention scenarios instead of optimistic locking with retries.

### Issue: Deadlocks
**Solution:** Always acquire locks in the same order. Use timeouts for lock acquisition.

### Issue: Poor Performance with Pessimistic Locks
**Solution:** Consider optimistic locking if conflicts are rare, or optimize query performance.

## Contributing

Feel free to fork this project and experiment with:
- Different isolation levels
- Optimistic vs. Pessimistic locking
- Custom retry strategies
- Performance benchmarking

## License

This project is for educational purposes to demonstrate transaction management concepts.

## References

- [Spring Framework Transaction Management](https://docs.spring.io/spring-framework/docs/current/reference/html/data-access.html#transaction)
- [JPA Locking](https://docs.oracle.com/javaee/7/tutorial/persistence-locking.htm)
- [PostgreSQL Transaction Isolation](https://www.postgresql.org/docs/current/transaction-iso.html)
- [Understanding Database Locking](https://en.wikipedia.org/wiki/Lock_(database))

---

**Happy Learning! 🚀**
