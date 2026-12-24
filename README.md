# Tomato Live – Order Dispatch and Live Tracking Backend

## Project Overview

Tomato Live is a Java Spring Boot REST API backend project designed to manage customer orders, delivery partners, order assignments and live delivery tracking.

## Technologies Used

- Java 21
- Spring Boot 3.5.6
- Spring Data JPA
- Spring Security
- H2 Database
- Maven
- REST API
- Swagger / OpenAPI
- Postman
- JUnit 5
- MockMvc
- Git and GitHub
- GitHub Actions

## Project Features

### V1 – Order Management
- Create orders
- Retrieve order details
- Update orders
- Delete orders
- Input validation
- Default order status: PLACED

### V2 – Customer Management
- Create customers
- Retrieve customer details
- Update customers
- Delete customers

### V3 – Delivery Partner Management
- Create delivery partners
- Retrieve delivery partner details
- Update delivery partners
- Delete delivery partners

### V4 – Live Delivery Tracking
- Create delivery tracking records
- Retrieve tracking information
- Update delivery location coordinates
- Track delivery status
- Automatically update timestamp

### V5 – Order and Delivery Partner Assignment
- Assign delivery partners to orders
- Retrieve assigned delivery partner details
- Handle invalid order IDs
- Handle invalid delivery partner IDs

## API Endpoints

### 1. Order APIs

| Method | Endpoint |
|---|---|
| POST | /api/orders |
| GET | /api/orders/{id} |
| PUT | /api/orders/{id} |
| DELETE | /api/orders/{id} |
| PUT | /api/orders/{orderId}/assign/{partnerId} |

### 2. Customer APIs

| Method | Endpoint |
|---|---|
| POST | /api/customers |
| GET | /api/customers |
| GET | /api/customers/{id} |
| PUT | /api/customers/{id} |
| DELETE | /api/customers/{id} |

### 3. Delivery Partner APIs

| Method | Endpoint |
|---|---|
| POST | /api/delivery-partners |
| GET | /api/delivery-partners |
| GET | /api/delivery-partners/{id} |
| PUT | /api/delivery-partners/{id} |
| DELETE | /api/delivery-partners/{id} |

### 4. Delivery Tracking APIs

| Method | Endpoint |
|---|---|
| POST | /api/delivery-tracking |
| GET | /api/delivery-tracking |
| GET | /api/delivery-tracking/{id} |
| PUT | /api/delivery-tracking/{id} |
| DELETE | /api/delivery-tracking/{id} |

## V5 Assignment Example

**Endpoint:**

PUT /api/orders/1/assign/1

**Expected Response:**

```json
{
  "orderId": 1,
  "item": "Tomato",
  "deliveryPartnerId": 1,
  "deliveryPartnerName": "Rahul",
  "message": "Delivery Partner assigned successfully"
}
```

## Swagger API Documentation

Swagger UI:

http://localhost:8085/swagger-ui/index.html

OpenAPI JSON:

http://localhost:8085/v3/api-docs

## Automated Testing

- JUnit 5
- Spring Boot Test
- MockMvc
- Controller API tests
- Validation and error response tests

**Latest test result:**
- Total tests: 23
- Failures: 0
- Errors: 0
- Skipped: 0
- Build: SUCCESS

## Continuous Integration

GitHub Actions is configured to run automated Maven tests and build the project.

## Database

H2 in-memory database with Spring Data JPA.

Note: Database data resets when the application restarts, depending on configuration.

## How to Run

1. Clone the repository.
2. Open the project in Eclipse.
3. Update Maven dependencies.
4. Run TomatoLiveBackendApplication.java.
5. Application starts on port 8085.
6. Access Swagger UI or test APIs using Postman.

## GitHub Repository

https://github.com/Rupalilok/tomato-live-backend

## Project Status

V1 – V5 implemented.

Automated tests passed and Swagger API documentation configured.