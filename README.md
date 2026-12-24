# Tomato Live – Order Dispatch and Live Tracking Backend

## Project Overview

Tomato Live is a Java Spring Boot REST API backend project designed to manage customer orders, customers, delivery partners, order assignments, and live delivery tracking.

The project demonstrates REST API development, database integration, input validation, exception handling, security, and automated API testing.

## Technologies Used

- Java 21
- Spring Boot 3.5.6
- Spring Data JPA
- Spring Security
- H2 In-Memory Database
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
- Create, retrieve, update, and delete orders.
- Input validation.
- Automatic order ID generation.
- Default order status: PLACED.

### V2 – Customer Management
- Create, retrieve, update, and delete customers.

### V3 – Delivery Partner Management
- Create, retrieve, update, and delete delivery partners.

### V4 – Live Delivery Tracking
- Create and retrieve delivery tracking records.
- Update delivery location coordinates.
- Track delivery status.
- Automatically update timestamps.

### V5 – Order and Delivery Partner Assignment
- Assign delivery partners to orders.
- Retrieve assigned delivery partner details.
- Handle invalid order IDs.
- Handle invalid delivery partner IDs.

### V6 – Order Status Management
- Update order status.
- Validate order status transitions.
- Handle invalid status transitions.
- Return appropriate error responses.

## API Endpoints

### 1. Order APIs

| Method | Endpoint |
|---|---|
| POST | /api/orders |
| GET | /api/orders/{id} |
| PUT | /api/orders/{id} |
| DELETE | /api/orders/{id} |
| PUT | /api/orders/{orderId}/assign/{partnerId} |
| PATCH | /api/orders/{id}/status |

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

`PUT /api/orders/1/assign/1`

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

## V6 Order Status Update Example

**Endpoint:**

`PATCH /api/orders/1/status`

**Request Body:**

```json
{
  "status": "ACCEPTED"
}
```

**Expected Response:**

```json
{
  "status": "ACCEPTED"
}
```

## Swagger API Documentation

Swagger UI:

http://localhost:8085/swagger-ui/index.html

OpenAPI JSON:

http://localhost:8085/v3/api-docs

## Automated Testing

JUnit 5, Spring Boot Test, and MockMvc are used for automated API testing.

**Latest Local Test Results:**

- Total tests: 26
- Failures: 0
- Errors: 0
- Skipped: 0
- Maven Build: SUCCESS

## Continuous Integration

GitHub Actions is configured to run automated Maven tests and build the project.

**Latest GitHub Actions Status:** SUCCESS

## Database

The application uses an H2 in-memory database with Spring Data JPA.

**Note:** Database records may reset when the application restarts, depending on configuration.

## How to Run

1. Clone the repository.
2. Import the project into Eclipse as a Maven project.
3. Update Maven dependencies.
4. Run `TomatoLiveBackendApplication.java`.
5. The application starts on port `8085`.
6. Access Swagger UI or test APIs using Postman.

## GitHub Repository

https://github.com/Rupalilok/tomato-live-backend

## Project Status

- V1 – V6 features implemented.
- Automated tests configured.
- 26 local automated tests passed.
- Maven build successful.
- GitHub Actions workflow successful.
- Swagger API documentation configured.

**Note:** JWT-protected API verification is pending.

## Author

Rupali Lokhande
