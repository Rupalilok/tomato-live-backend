# Tomato Live Backend

## Project Overview
Tomato Live Backend is a RESTful API application developed using Java and Spring Boot. It provides order management functionality, including creating new customer orders and retrieving order details.

This project demonstrates REST API development, database integration, input validation, exception handling, and automated API testing.

## Technologies Used
- Java 21
- Spring Boot 3.5.6
- Spring Data JPA
- H2 In-Memory Database
- Maven
- REST API
- Postman
- JUnit 5
- MockMvc

## Features
- Create customer orders.
- Retrieve order details using Order ID.
- Automatic order ID generation.
- Default order status: PLACED.
- Input validation.
- Exception handling for invalid and missing orders.
- Automated API testing.

## API Endpoints

### 1. Create Order

**Method:** POST

**Endpoint:** `/api/orders`

**Request Body:**
```json
{
  "item": "Pizza"
}
```

**Expected Response:** 201 Created

### 2. Get Order

**Method:** GET

**Endpoint:** `/api/orders/1`

**Expected Response:** 200 OK

### 3. Get Invalid Order

**Method:** GET

**Endpoint:** `/api/orders/9999`

**Expected Response:** 404 Not Found

## Input Validation
- Item name is required.
- Empty item names are not allowed.
- Maximum item name length is 50 characters.
- Extra spaces are trimmed.

## Database
The application uses an H2 in-memory database with Spring Data JPA to store order details.

**Note:** Database records are reset when the application restarts.

## Automated Testing

JUnit 5 and MockMvc are used for API testing.

### Test Scenarios
- Verify successful order creation.
- Verify retrieval of an existing order.
- Verify 404 response for an unknown order.

## How to Run

1. Clone or download this repository.
2. Import the project into Eclipse as a Maven project.
3. Run `TomatoLiveBackendApplication.java`.
4. The application starts on port 8082.
5. Test the APIs using Postman.

## Project Status
**Version 1:** Core Order Management API with automated testing.

## Author
Rupali Lokhande
