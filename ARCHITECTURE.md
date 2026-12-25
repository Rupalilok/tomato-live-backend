# Tomato Live – System Architecture

## 1. Overview

Tomato Live is a Spring Boot backend application for order management, automated delivery partner assignment, delivery tracking, and payment webhook processing.

The application follows a layered architecture.

## 2. Technology Stack

- Java 21
- Spring Boot 3.5.6
- Spring Data JPA
- Spring Security and JWT
- H2 Database
- Maven
- REST APIs
- WebSocket / STOMP
- JUnit 5 and Mockito
- Swagger / OpenAPI

## 3. Application Architecture

The application uses the following layers:

### Controller Layer
Responsible for receiving HTTP requests, validating request data, and returning API responses.

Examples:
- OrderController
- CustomerController
- DeliveryPartnerController
- DeliveryTrackingController
- DeliveryOfferController
- AuthController
- PaymentWebhookController

### Service Layer
Contains business logic and application workflows.

Examples:
- OrderService
- OrderCreationService
- AsyncDispatchService
- DeliveryOfferService
- DeliveryTrackingService
- PaymentWebhookService
- PaymentSignatureService

### Repository Layer
Uses Spring Data JPA to communicate with the database.

Repositories manage orders, customers, delivery partners, delivery offers, tracking records, and webhook events.

### Entity Layer
Contains JPA entities representing database tables.

Examples:
- Order
- Customer
- DeliveryPartner
- DeliveryOffer
- DeliveryTracking
- PaymentWebhookEvent

## 4. Order Processing Flow

1. Client sends an order creation request.
2. OrderController validates the request.
3. OrderCreationService creates and saves the order.
4. Idempotency record prevents duplicate order creation.
5. An order dispatch event is published.
6. After transaction commit, asynchronous dispatch begins.
7. The nearest eligible delivery partner is selected.
8. A delivery offer is created.

## 5. Automated Delivery Dispatch

1. The system identifies available delivery partners.
2. It calculates geographical distance using the Haversine formula.
3. The nearest eligible partner receives an offer.
4. The partner can accept or reject the offer.
5. Expired offers are processed by the scheduler.
6. The next eligible partner can receive an offer.

## 6. Live Tracking Architecture

1. Delivery partners update their current coordinates.
2. Tracking services save location information.
3. LiveTrackingService broadcasts updates.
4. WebSocket clients subscribe to the relevant order topic.
5. Clients receive live delivery updates.

WebSocket configuration:
- Endpoint: `/ws`
- Broker prefix: `/topic`
- Order tracking topic: `/topic/order/{orderId}`

## 7. ETA Calculation

The ETA service calculates the distance between the delivery partner and the delivery destination.

It estimates delivery time using an assumed average speed of 25 km/h and returns the estimated arrival time.

## 8. Payment Webhook Flow

1. Payment provider sends a webhook request.
2. PaymentWebhookController receives the raw JSON body.
3. PaymentSignatureService validates the HMAC-SHA256 signature and timestamp.
4. PaymentWebhookService validates the event and order.
5. Duplicate event IDs are rejected from repeated processing.
6. A successful payment event updates the order status to ACCEPTED.
7. The webhook event is stored in the database.

## 9. Security Architecture

- Spring Security protects secured API endpoints.
- JWT is used for authentication.
- BCrypt is used for password hashing.
- Authentication endpoints are publicly accessible.
- Payment webhook endpoint is configured as public and verifies its own signature.

Runtime security verification is pending.

## 10. Database

The application uses H2 in-memory database with Spring Data JPA.

JPA repositories provide database access and transaction management.

## 11. Testing Architecture

Automated testing uses:
- JUnit 5
- Mockito
- Spring Boot Test
- MockMvc

Latest verified result:
- 62 tests successful
- 0 failures
- 0 errors

Live integration testing is tracked separately.

## 12. Future Improvements

- Complete JWT and webhook integration verification.
- Add comprehensive end-to-end tests.
- Configure production database.
- Add deployment configuration.
- Improve monitoring and logging.
- Add concurrency protection for delivery offer acceptance.