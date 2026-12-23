# Tomato Live Backend

## Project Overview
Tomato Live Backend is a Spring Boot REST API project developed using Java.
It provides APIs to create and retrieve customer orders.

## Technologies Used
- Java 21
- Spring Boot 3.5.6
- Spring Data JPA
- H2 Database
- Maven
- REST API
- Postman
- JUnit 5
- MockMvc

## Features
- Create a new order
- Retrieve order details using Order ID
- Automatic order ID generation
- Default order status: PLACED
- Input validation
- Handles invalid and missing order requests
- Automated API testing

## API Endpoints

### 1. Create Order

**Method:** POST

**Endpoint:**
`http://localhost:8082/api/orders`

**Request Body:**
```json
{
  "item": "Pizza"
}
```

**Expected Status:** 201 Created

### 2. Get Order

**Method:** GET

**Endpoint:**
`http://localhost:8082/api/orders/1`

**Expected Status:** 200 OK

### 3. Get Invalid Order

**Method:** GET

**Endpoint:**
`http://localhost:8082/api/orders/9999`

**Expected Status:** 404 Not Found

## Validation
- Item name is required.
- Empty item names are not allowed.
- Maximum item name length is 50 characters.
- Extra spaces are trimmed.

## Database
H2 in-memory database is used with Spring Data JPA for storing order details.

Note: Data is reset when the application restarts.

## Automated Testing
JUnit tests are implemented using Spring Boot Test and MockMvc.

Test scenarios:
- Create order successfully.
- Retrieve an existing order.
- Verify 404 response for an unknown order.

## How to Run

1. Clone or download the project.
2. Open the project in Eclipse.
3. Run `TomatoLiveBackendApplication.java`.
4. The application starts on port 8082.
5. Test APIs using Postman.

## Project Status
Version 1 - Core Order Management API and automated testing.