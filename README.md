# Smart Airport Ride Pooling Backend

## 1. Overview
A scalable backend system designed to group airport passengers into shared cabs, optimizing routes and pricing while handling high concurrency (10k users, 100 req/s).

---

## 2. Tech Stack & Assumptions

### Tech Stack
*   **Language**: Java 17 (OpenJDK)
*   **Framework**: Spring Boot 3.2.3
*   **Database**: MongoDB 6.0 (chosen for native Geospatial support).
*   **Caching/Locking**: Redis 7.0 (Redisson Client).
*   **Containerization**: Docker & Docker Compose.
*   **Testing**: JUnit 5, k6 (Load Testing).

### Assumptions
*   **Location Data**: All coordinates are in WGS84 format (standard GPS).
*   **Currency**: All prices are in abstract currency units (e.g., USD/INR).
*   **Vehicle Capacity**: Fixed at 4 seats for simplicity (configurable in code).
*   **Single Direction Flow**: Optimization focuses primarily on "Airport to City" or "City to Airport" flows, which is typical for airport pooling.
*   **Dev Environment**: Docker is installed and running on the host machine.

---

## 3. Setup and Run Instructions

### Prerequisites
*   Docker & Docker Compose
*   Java 17+ (optional if just running docker, required for dev)
*   Maven (optional if using `mvnw`)

### Steps
1.  **Clone/Open the Repository**:
    ```bash
    cd smart-car-ride-pooling
    ```

2.  **Start Infrastructure (Database & Cache)**:
    ```bash
    docker compose up -d
    ```
    *   Starts MongoDB on port `27017`.
    *   Starts Redis on port `6379`.

3.  **Run the Application**:
    ```bash
    mvn spring-boot:run
    ```
    *   The application will start on port `8080`.

4.  **Verify**:
    *   Open your browser to [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) to see the API docs.

---

## 4. API Documentation

You can view the interactive Swagger UI at `http://localhost:8080/swagger-ui.html`.

### Endpoints

#### **Rider APIs**

*   **`POST /api/rides/book`**
    *   **Description**: Book a ride and triggers matching.
    *   **Body**:
        ```json
        {
          "userId": "user123",
          "pickupLat": 12.9716,
          "pickupLon": 77.5946,
          "dropoffLat": 13.1986,
          "dropoffLon": 77.7066
        }
        ```
    *   **Response**: `200 OK` with Ride details and Status (`MATCHED`, `SEARCHING`).

*   **`GET /api/rides/{id}`**
    *   **Description**: Get the current status of a ride.

#### **Driver/Cab APIs**

*   **`POST /api/cabs/`**
    *   **Description**: Register a new cab.
    *   **Body**:
        ```json
        {
          "driverName": "John Doe",
          "licensePlate": "KA-01-AB-1234",
          "capacity": 4,
          "available": true,
          "location": { "x": 77.5946, "y": 12.9716, "type": "Point" }
        }
        ```

*   **`PATCH /api/cabs/{id}/location`**
    *   **Description**: Update cab's real-time location.
    *   **Body**: `{ "lat": 12.9800, "lon": 77.6000 }`

---

## 5. Sample Test Data

Copy and paste these JSON snippets into your API client (Postman/cURL) to test the flow.

### Scenario: Happy Path (Match Found)

**Step 1: Register a Cab (Driver)**
**URL**: `POST http://localhost:8080/api/cabs/`
```json
{
  "driverName": "Driver John",
  "licensePlate": "KA-05-MJ-1001",
  "capacity": 4,
  "available": true,
  "location": {
    "type": "Point",
    "coordinates": [ 77.5946, 12.9716 ]
  }
}
```
> **Note**: This cab is at `(77.5946, 12.9716)`.

**Step 2: Book a Ride (Rider)**
**URL**: `POST http://localhost:8080/api/rides/book`
```json
{
  "userId": "Alice",
  "pickupLat": 12.9716,
  "pickupLon": 77.5946,
  "dropoffLat": 13.1986,
  "dropoffLon": 77.7066
}
```
*   **Pickup**: Same location as the cab.
*   **Result**: You should receive a `200 OK` with status `"MATCHED"` and a valid `tripId`.

---

## 6. Algorithm Complexity

### Ride Matching (Greedy Heuristic)
*   **Geospatial Query**: `O(log N)` using MongoDB's `2dsphere` index (B-tree variant/Geohash).
*   **Filter & Score**: `O(M)` where `M` is the number of active trips found nearby (usually small, filtered by radius).
*   **Total Complexity**: **`O(log N + M)`** per request.
*   *Why this fits*: Essential for maintaining <300ms latency. Exact VRP (Vehicle Routing Problem) is NP-Hard and too slow for real-time.

### Pricing
*   **Complexity**: `O(1)`. Constant time calculation based on Haversine distance formula.

### Concurrency
*   **Locking**: Uses Redis distributed locks (Redisson). Acquiring a lock is `O(1)`.

---

## 7. Testing Strategy

### A. Java Tests (Functional & Concurrency)
We use **JUnit 5** & **Spring Boot Test** for verifying correctness and logic.
*   **Unit Tests**: `PricingServiceTest`, `GeospatialUtilTest` (Fast, isolated).
*   **Integration Tests**: `SimpleFlowTest` (End-to-End flow).
*   **Concurrency Test**: `RideBookingIntegrationTest` (Simulates 100 concurrent users to verify thread safety).

**Run Java Tests:**
```bash
mvn test
```

### B. Load Testing (Performance)
We use **k6** (JavaScript) to validate the non-functional requirement of **100 requests per second**. While Java tests check *correctness* under load, `k6` checks *latency and throughput*.

### Install k6
k6 is a modern load testing tool built for developers. You need to install it on your machine first.

**Mac (using Homebrew):**
```bash
brew install k6
```
**Windows (using Chocolatey):**
```bash
choco install k6
```

**Run Load Test:**
* _Make sure your Spring Boot application is running (mvn spring-boot:run)._ 
* _Then, open a terminal in your project directory (where load_test.js is located) and run:_
```bash
k6 run load_test.js
```

### **Author**: _**Tushar Swarnkar**_
