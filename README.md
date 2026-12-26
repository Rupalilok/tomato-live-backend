# Tomato Live – Order Dispatch and Live Tracking Backend

## Project Overview

Tomato Live is a Java Spring Boot REST API backend designed to manage customer orders, customers, delivery partners, automated order dispatch, delivery offers, payment webhook handling, and live delivery tracking.

The project demonstrates REST API development, database integration, validation, exception handling, JWT authentication, asynchronous processing, real-time communication, and automated testing.

## Technologies Used

- Java 21
- Spring Boot 3.5.6
- Spring Data JPA
- Spring Security
- JWT Authentication
- H2 In-Memory Database
- Maven
- REST API
- Swagger / OpenAPI
- Postman
- JUnit 5
- Mockito
- MockMvc
- WebSocket / STOMP
- HMAC-SHA256
- Git and GitHub
- GitHub Actions
- Docker
- Render Cloud Deployment

## Project Features

### 1. Order Management

- Create, retrieve, update, and delete orders.
- Input validation.
- Automatic order ID generation.
- Default order status: PLACED.
- Order status transition validation.
- Idempotent order creation using Idempotency-Key.
- Store delivery and pickup coordinates.

### 2. Customer Management

- Create, retrieve, update, and delete customers.

### 3. Delivery Partner Management

- Create, retrieve, update, and delete delivery partners.
- Update delivery partner location.
- Track delivery partner availability.
- Detect inactive delivery partners and mark them offline.

### 4. Automated Order Dispatch

- Asynchronous order dispatch.
- Find the nearest available delivery partner using geographical distance.
- Create delivery offers.
- Accept or reject delivery offers.
- Expire offers automatically.
- Send offers to the next eligible delivery partner.

### 5. Live Delivery Tracking

- Create and retrieve delivery tracking records.
- Update delivery location coordinates.
- Track delivery status.
- Automatically update timestamps.
- Broadcast live tracking updates using WebSocket.

### 6. ETA Calculation

- Calculate distance between delivery partner and destination.
- Estimate delivery time.
- Calculate estimated arrival time.

### 7. Payment Webhook

- Receive payment webhook events.
- Verify HMAC-SHA256 signatures.
- Validate webhook timestamps.
- Reject invalid signatures.
- Prevent duplicate event processing using event IDs.
- Update order status after successful payment events.

### 8. Security

- Spring Security configuration.
- JWT authentication.
- Password encryption using BCrypt.
- Public authentication and payment webhook routes.
- Protected API endpoints.

### 9. Order Status Management

- Update order status.
- Validate allowed status transitions.
- Handle invalid status transitions.
- Return appropriate error responses.

## Main API Endpoints

### Order APIs

| Method | Endpoint |
|---|---|
| POST | `/api/orders` |
| GET | `/api/orders` |
| GET | `/api/orders/{id}` |
| PUT | `/api/orders/{id}` |
| DELETE | `/api/orders/{id}` |
| PUT | `/api/orders/{orderId}/assign/{partnerId}` |
| PATCH | `/api/orders/{id}/status` |

### Customer APIs

| Method | Endpoint |
|---|---|
| POST | `/api/customers` |
| GET | `/api/customers` |
| GET | `/api/customers/{id}` |
| PUT | `/api/customers/{id}` |
| DELETE | `/api/customers/{id}` |

### Delivery Partner APIs

| Method | Endpoint |
|---|---|
| POST | `/api/delivery-partners` |
| GET | `/api/delivery-partners` |
| GET | `/api/delivery-partners/{id}` |
| PUT | `/api/delivery-partners/{id}` |
| DELETE | `/api/delivery-partners/{id}` |

### Delivery Tracking APIs

| Method | Endpoint |
|---|---|
| POST | `/api/delivery-tracking` |
| GET | `/api/delivery-tracking` |
| GET | `/api/delivery-tracking/{id}` |
| PUT | `/api/delivery-tracking/{id}` |
| DELETE | `/api/delivery-tracking/{id}` |
| GET | `/api/delivery-tracking/order/{orderId}/eta` |

### Authentication APIs

| Method | Endpoint |
|---|---|
| POST | `/api/auth/register` |
| POST | `/api/auth/login` |

### Payment Webhook API

| Method | Endpoint |
|---|---|
| POST | `/api/payments/webhook` |

## WebSocket

- STOMP endpoint: `/ws`
- Message broker prefix: `/topic`
- Live order tracking topic: `/topic/order/{orderId}`

## Payment Webhook Signature

The payment webhook uses HMAC-SHA256 signature verification.

Expected signature header format:

`X-Signature: t=<timestamp>,v1=<signature>`

The signed payload is:

`<timestamp>.<raw JSON request body>`

The webhook secret is configured through the `PAYMENT_WEBHOOK_SECRET` environment variable.

Never expose production webhook secrets in source code or public repositories.

## Automated Testing

JUnit 5, Mockito, Spring Boot Test, and MockMvc are used for automated testing.

Latest verified local automated test results:

- Total tests: 62
- Failures: 0
- Errors: 0
- Maven Build: SUCCESS

## Live API Verification

The following features have been successfully verified using the deployed application and Swagger UI:

- User registration and login.
- JWT authentication for protected APIs.
- Order creation and retrieval.
- Delivery partner creation.
- Delivery partner assignment.
- Order delivery location update.
- ETA calculation.
- Payment webhook signature verification.
- Duplicate payment event protection.
- Payment success updates order status to ACCEPTED.
- Complete order status lifecycle:
  - PLACED
  - ACCEPTED
  - READY
  - PICKED_UP
  - DELIVERED

Example verified ETA result:

- Distance: 2.23 km
- Estimated delivery time: 6 minutes

## Continuous Integration

GitHub Actions is configured to run Maven tests and build the project.

## Docker Deployment

The project includes a Dockerfile for containerized deployment.

The application supports a dynamic server port through the `PORT` environment variable.

## Cloud Deployment

The application is deployed on Render.

Live Application:

https://tomato-live-backend-qnyp.onrender.com

Production Swagger UI:

https://tomato-live-backend-qnyp.onrender.com/swagger-ui/index.html

OpenAPI JSON:

https://tomato-live-backend-qnyp.onrender.com/v3/api-docs

## Database

The application uses an H2 in-memory database with Spring Data JPA.

Database records may reset when the application restarts or redeploys.

## How to Run

1. Clone the repository.
2. Import the project into Eclipse as a Maven project.
3. Update Maven dependencies.
4. Configure the required environment variables.
5. Run `TomatoLiveBackendApplication.java`.
6. The application starts on port `8085` by default.
7. Access Swagger UI or test APIs using Postman.

## GitHub Repository

https://github.com/Rupalilok/tomato-live-backend

## Project Status

- V1–V6 project features implemented.
- Automated tests configured.
- Latest verified local automated tests: 62 passed.
- Maven build successful.
- Docker configuration completed.
- GitHub repository updated.
- Render cloud deployment successful.
- JWT authentication verified.
- Payment webhook and duplicate event protection verified.
- ETA calculation verified.
- Order lifecycle successfully verified through DELIVERED.

## AI Usage Log

AI tools were used as development assistance during this project.

- ChatGPT was used to understand Spring Boot concepts and implementation approaches.
- AI assistance was used to troubleshoot compilation errors, API errors, and deployment issues.
- AI suggestions were used while preparing documentation and test scenarios.
- The developer reviewed and modified the generated suggestions.
- The application was built, executed, and tested by the developer.
- APIs were verified using Swagger UI and the deployed application.

AI was used as an assistance tool. The developer is responsible for the final implementation, testing, and project submission.

## Author

Rupali Lokhande
