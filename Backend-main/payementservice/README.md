# Payment Service

A Spring Boot microservice for handling payments using Stripe integration.

## Features

- Create payment intents with Stripe
- Confirm payments with payment methods
- Track payment status
- Cancel payments
- Query payments by ID, ride ID, or user ID
- Eureka service discovery integration
- MySQL database persistence

## Technology Stack

- Java 17
- Spring Boot 3.2.0
- Spring Cloud (Eureka Client)
- Stripe Java SDK 24.3.0
- MySQL 8.0
- Maven

## API Endpoints

### Payment Operations

- `POST /payments/create` - Create a new payment
- `POST /payments/{paymentId}/confirm` - Confirm a payment with payment method
- `GET /payments/{paymentId}` - Get payment by ID
- `GET /payments/ride/{rideId}` - Get payment by ride ID
- `GET /payments/user/{userId}` - Get all payments for a user
- `POST /payments/{paymentId}/cancel` - Cancel a payment
- `GET /payments/health` - Health check

## Configuration

### Environment Variables

- `SPRING_DATASOURCE_URL` - MySQL database URL
- `SPRING_DATASOURCE_USERNAME` - Database username
- `SPRING_DATASOURCE_PASSWORD` - Database password
- `STRIPE_API_KEY` - Stripe secret API key
- `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` - Eureka server URL

### Default Configuration

```yaml
server:
  port: 8086

spring:
  application:
    name: payment-service
```

## Running Locally

### Prerequisites

- Java 17
- Maven 3.9+
- MySQL 8.0
- Stripe account with API key

### Steps

1. Create MySQL database:
```sql
CREATE DATABASE payment_db;
```

2. Set environment variables:
```bash
export STRIPE_API_KEY=your_stripe_secret_key
export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3311/payment_db
export SPRING_DATASOURCE_USERNAME=root
export SPRING_DATASOURCE_PASSWORD=123456
```

3. Build and run:
```bash
mvn clean install
mvn spring-boot:run
```

## Running with Docker

```bash
docker build -t payment-service .
docker run -p 8086:8086 \
  -e STRIPE_API_KEY=your_stripe_key \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://mysql-payment:3306/payment_db \
  payment-service
```

## Payment Flow

1. **Create Payment**: Client calls `/payments/create` with ride details
   - Service creates a Stripe PaymentIntent
   - Returns payment details with client secret

2. **Confirm Payment**: Client collects payment method and calls `/payments/{id}/confirm`
   - Service confirms the PaymentIntent with Stripe
   - Updates payment status based on Stripe response

3. **Track Status**: Client can query payment status using various endpoints

## Database Schema

```sql
CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ride_id VARCHAR(255) NOT NULL,
    user_id BIGINT NOT NULL,
    amount DOUBLE NOT NULL,
    currency VARCHAR(10) NOT NULL,
    status VARCHAR(50) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    description TEXT,
    stripe_payment_intent_id VARCHAR(255),
    stripe_charge_id VARCHAR(255),
    stripe_client_secret VARCHAR(255),
    failure_reason TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
```

## Payment Status Values

- `PENDING` - Payment created, awaiting confirmation
- `PROCESSING` - Payment is being processed
- `SUCCEEDED` - Payment completed successfully
- `FAILED` - Payment failed
- `CANCELLED` - Payment was cancelled
- `REFUNDED` - Payment was refunded

## Integration with Other Services

This service is called by:
- **Ride Management Service** - Creates initial payment when ride is booked
- **Fare Service** - Creates payment after fare calculation

## Error Handling

All endpoints return appropriate HTTP status codes:
- `200 OK` - Successful operation
- `201 Created` - Payment created successfully
- `404 Not Found` - Payment not found
- `500 Internal Server Error` - Server error with details

## Logging

The service uses SLF4J with Logback for logging. Log levels can be configured in `application.yml`.

## Health Check

Access `/payments/health` or `/actuator/health` to check service status.
