# Payment Service Architecture

## 🏗️ System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Frontend (React)                         │
│                      http://localhost:5173                       │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             │ HTTP/REST
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                      API Gateway (8056)                          │
│                    Routes: /payments/*                           │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             │ Load Balanced
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                   Payment Service (8086)                         │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │              PaymentController                            │  │
│  │  - POST /payments/create                                  │  │
│  │  - POST /payments/{id}/confirm                            │  │
│  │  - GET  /payments/{id}                                    │  │
│  │  - GET  /payments/ride/{rideId}                           │  │
│  │  - GET  /payments/user/{userId}                           │  │
│  │  - POST /payments/{id}/cancel                             │  │
│  └────────────────────┬─────────────────────────────────────┘  │
│                       │                                          │
│  ┌────────────────────▼─────────────────────────────────────┐  │
│  │              PaymentService                               │  │
│  │  - createPayment()                                        │  │
│  │  - confirmPayment()                                       │  │
│  │  - getPaymentById()                                       │  │
│  │  - getPaymentByRideId()                                   │  │
│  │  - getPaymentsByUserId()                                  │  │
│  │  - cancelPayment()                                        │  │
│  │  - updatePaymentStatus()                                  │  │
│  └────────────────────┬─────────────────────────────────────┘  │
│                       │                                          │
│  ┌────────────────────▼─────────────────────────────────────┐  │
│  │           PaymentRepository (JPA)                         │  │
│  │  - findById()                                             │  │
│  │  - findByRideId()                                         │  │
│  │  - findByUserId()                                         │  │
│  │  - findByStripePaymentIntentId()                          │  │
│  └───────────────────────────────────────────────────────────┘  │
└──────────────────┬──────────────────────┬──────────────────────┘
                   │                      │
                   │                      │
                   ▼                      ▼
    ┌──────────────────────┐  ┌──────────────────────┐
    │   MySQL Database     │  │    Stripe API        │
    │   payment_db         │  │  stripe.com          │
    │   Port: 3311         │  │  Payment Processing  │
    └──────────────────────┘  └──────────────────────┘
```

## 🔄 Payment Flow Sequence

```
User          Frontend       API Gateway    Payment Service    Stripe API    Database
 │                │               │                │               │            │
 │ Book Ride      │               │                │               │            │
 ├───────────────>│               │                │               │            │
 │                │ Create Payment│                │               │            │
 │                ├──────────────>│                │               │            │
 │                │               │ POST /create   │               │            │
 │                │               ├───────────────>│               │            │
 │                │               │                │ Create Intent │            │
 │                │               │                ├──────────────>│            │
 │                │               │                │<──────────────┤            │
 │                │               │                │ PaymentIntent │            │
 │                │               │                │               │            │
 │                │               │                │ Save Payment  │            │
 │                │               │                ├───────────────────────────>│
 │                │               │                │<───────────────────────────┤
 │                │               │<───────────────┤               │            │
 │                │<──────────────┤ Client Secret  │               │            │
 │<───────────────┤               │                │               │            │
 │ Client Secret  │               │                │               │            │
 │                │               │                │               │            │
 │ Enter Card     │               │                │               │            │
 ├───────────────>│               │                │               │            │
 │                │ Confirm (Stripe.js)            │               │            │
 │                ├───────────────────────────────────────────────>│            │
 │                │<───────────────────────────────────────────────┤            │
 │                │               │                │ Success       │            │
 │                │               │                │               │            │
 │                │ Update Status │                │               │            │
 │                ├──────────────>│                │               │            │
 │                │               │ POST /confirm  │               │            │
 │                │               ├───────────────>│               │            │
 │                │               │                │ Update Status │            │
 │                │               │                ├───────────────────────────>│
 │                │               │                │<───────────────────────────┤
 │                │               │<───────────────┤               │            │
 │                │<──────────────┤ Success        │               │            │
 │<───────────────┤               │                │               │            │
 │ Payment Done   │               │                │               │            │
```

## 📦 Component Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                      Payment Service                             │
│                                                                  │
│  ┌────────────────┐  ┌────────────────┐  ┌────────────────┐   │
│  │   Controller   │  │   Service      │  │   Repository   │   │
│  │   Layer        │  │   Layer        │  │   Layer        │   │
│  │                │  │                │  │                │   │
│  │ - REST API     │─>│ - Business     │─>│ - Data Access  │   │
│  │ - Validation   │  │   Logic        │  │ - JPA/Hibernate│   │
│  │ - Error        │  │ - Stripe       │  │ - Queries      │   │
│  │   Handling     │  │   Integration  │  │                │   │
│  └────────────────┘  └────────────────┘  └────────────────┘   │
│                                                                  │
│  ┌────────────────┐  ┌────────────────┐  ┌────────────────┐   │
│  │   Config       │  │   Model        │  │   DTO          │   │
│  │                │  │                │  │                │   │
│  │ - Stripe       │  │ - Payment      │  │ - Request      │   │
│  │ - CORS         │  │ - Status       │  │ - Response     │   │
│  │ - Database     │  │                │  │                │   │
│  └────────────────┘  └────────────────┘  └────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

## 🗄️ Database Schema

```
┌─────────────────────────────────────────────────────────────────┐
│                         payments                                 │
├─────────────────────────────────────────────────────────────────┤
│ id                        BIGINT         PRIMARY KEY             │
│ ride_id                   VARCHAR(255)   NOT NULL                │
│ user_id                   BIGINT         NOT NULL                │
│ amount                    DOUBLE         NOT NULL                │
│ currency                  VARCHAR(10)    NOT NULL                │
│ status                    VARCHAR(50)    NOT NULL                │
│ payment_method            VARCHAR(50)    NOT NULL                │
│ description               TEXT                                   │
│ stripe_payment_intent_id  VARCHAR(255)                           │
│ stripe_charge_id          VARCHAR(255)                           │
│ stripe_client_secret      VARCHAR(255)                           │
│ failure_reason            TEXT                                   │
│ created_at                TIMESTAMP      NOT NULL                │
│ updated_at                TIMESTAMP                              │
├─────────────────────────────────────────────────────────────────┤
│ Indexes:                                                         │
│   - idx_ride_id (ride_id)                                        │
│   - idx_user_id (user_id)                                        │
│   - idx_stripe_payment_intent_id (stripe_payment_intent_id)     │
└─────────────────────────────────────────────────────────────────┘
```

## 🔄 State Machine

```
Payment Status State Machine:

    ┌─────────┐
    │ PENDING │ ◄─── Initial state when payment is created
    └────┬────┘
         │
         ├──────────────┐
         │              │
         ▼              ▼
  ┌────────────┐  ┌──────────┐
  │ PROCESSING │  │ CANCELLED│ ◄─── User cancels before processing
  └─────┬──────┘  └──────────┘
        │
        ├──────────────┐
        │              │
        ▼              ▼
  ┌──────────┐   ┌────────┐
  │SUCCEEDED │   │ FAILED │
  └────┬─────┘   └────────┘
       │
       ▼
  ┌──────────┐
  │ REFUNDED │ ◄─── After successful payment is refunded
  └──────────┘
```

## 🌐 Service Integration Map

```
┌──────────────────────────────────────────────────────────────────┐
│                    Microservices Ecosystem                        │
│                                                                   │
│  ┌─────────────┐         ┌─────────────┐         ┌────────────┐ │
│  │   Eureka    │◄────────┤   Payment   │────────►│   Stripe   │ │
│  │   Server    │         │   Service   │         │    API     │ │
│  │   :8761     │         │   :8086     │         │            │ │
│  └─────────────┘         └──────┬──────┘         └────────────┘ │
│                                 │                                │
│                                 │                                │
│                    ┌────────────┼────────────┐                   │
│                    │            │            │                   │
│                    ▼            ▼            ▼                   │
│            ┌──────────┐  ┌──────────┐  ┌──────────┐            │
│            │   Ride   │  │   Fare   │  │   API    │            │
│            │ Service  │  │ Service  │  │ Gateway  │            │
│            │  :8083   │  │  :8085   │  │  :8056   │            │
│            └──────────┘  └──────────┘  └──────────┘            │
│                                                                   │
│  ┌─────────────┐                                                 │
│  │   MySQL     │◄────────────────────────────────────────────┐  │
│  │  payment_db │                                              │  │
│  │   :3311     │                                              │  │
│  └─────────────┘                                              │  │
│                                                                │  │
└────────────────────────────────────────────────────────────────┘
```

## 🔐 Security Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                      Security Layers                             │
│                                                                  │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │ Layer 1: Network Security                                  │ │
│  │  - CORS Configuration                                      │ │
│  │  - Allowed Origins: localhost:5173, localhost:3000         │ │
│  │  - HTTPS in Production                                     │ │
│  └────────────────────────────────────────────────────────────┘ │
│                                                                  │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │ Layer 2: API Security                                      │ │
│  │  - Input Validation (@Valid)                               │ │
│  │  - Request/Response DTOs                                   │ │
│  │  - Error Message Sanitization                              │ │
│  └────────────────────────────────────────────────────────────┘ │
│                                                                  │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │ Layer 3: Payment Security                                  │ │
│  │  - Stripe API Key (Environment Variable)                   │ │
│  │  - PCI Compliance (Stripe handles card data)               │ │
│  │  - Client Secret for frontend                              │ │
│  │  - No card data stored in database                         │ │
│  └────────────────────────────────────────────────────────────┘ │
│                                                                  │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │ Layer 4: Database Security                                 │ │
│  │  - Credentials in Environment Variables                    │ │
│  │  - Connection Encryption (SSL)                             │ │
│  │  - Prepared Statements (JPA)                               │ │
│  └────────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

## 📊 Data Flow

```
Create Payment Flow:
──────────────────────

Request → Validation → Service → Stripe API → Database → Response
   │          │           │          │           │          │
   │          │           │          │           │          │
   ▼          ▼           ▼          ▼           ▼          ▼
{rideId,   @Valid     Business   Create      Save       {id,
 userId,   checks     logic      Payment     payment    status,
 amount}              + Stripe   Intent      record     clientSecret}
                      calls


Confirm Payment Flow:
─────────────────────

Request → Get Payment → Stripe Confirm → Update DB → Response
   │          │              │              │           │
   │          │              │              │           │
   ▼          ▼              ▼              ▼           ▼
{paymentId, Find by ID   Confirm with   Update      {id,
 methodId}               payment        status      status:
                         method                     SUCCEEDED}
```

## 🎯 Technology Stack

```
┌─────────────────────────────────────────────────────────────────┐
│                      Technology Stack                            │
│                                                                  │
│  Backend Framework:                                              │
│    ├─ Spring Boot 3.2.0                                          │
│    ├─ Spring Cloud 2023.0.0                                      │
│    └─ Java 17                                                    │
│                                                                  │
│  Payment Processing:                                             │
│    └─ Stripe Java SDK 24.3.0                                     │
│                                                                  │
│  Database:                                                       │
│    ├─ MySQL 8.0                                                  │
│    ├─ Spring Data JPA                                            │
│    └─ Hibernate                                                  │
│                                                                  │
│  Service Discovery:                                              │
│    └─ Netflix Eureka Client                                      │
│                                                                  │
│  Build & Deploy:                                                 │
│    ├─ Maven 3.9+                                                 │
│    └─ Docker                                                     │
│                                                                  │
│  Utilities:                                                      │
│    ├─ Lombok                                                     │
│    ├─ Spring Boot Actuator                                       │
│    └─ Bean Validation                                            │
└─────────────────────────────────────────────────────────────────┘
```

## 🚀 Deployment Architecture

```
Development Environment:
────────────────────────

┌─────────────┐  ┌─────────────┐  ┌─────────────┐
│   Local     │  │   Docker    │  │   Docker    │
│   Maven     │  │   MySQL     │  │   Eureka    │
│   :8086     │  │   :3311     │  │   :8761     │
└─────────────┘  └─────────────┘  └─────────────┘


Production Environment (Docker Compose):
────────────────────────────────────────

┌──────────────────────────────────────────────────────────┐
│                    Docker Network                         │
│                                                           │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌─────────┐ │
│  │ Payment  │  │  MySQL   │  │  Eureka  │  │   API   │ │
│  │ Service  │  │ payment  │  │  Server  │  │ Gateway │ │
│  │Container │  │Container │  │Container │  │Container│ │
│  └──────────┘  └──────────┘  └──────────┘  └─────────┘ │
│                                                           │
│  All services communicate via internal Docker network    │
└──────────────────────────────────────────────────────────┘
```

## 📈 Scalability

```
Horizontal Scaling:
───────────────────

                    ┌─────────────┐
                    │ Load        │
                    │ Balancer    │
                    └──────┬──────┘
                           │
          ┌────────────────┼────────────────┐
          │                │                │
          ▼                ▼                ▼
    ┌──────────┐     ┌──────────┐     ┌──────────┐
    │ Payment  │     │ Payment  │     │ Payment  │
    │Service #1│     │Service #2│     │Service #3│
    └────┬─────┘     └────┬─────┘     └────┬─────┘
         │                │                │
         └────────────────┼────────────────┘
                          │
                    ┌─────▼─────┐
                    │   MySQL   │
                    │  Cluster  │
                    └───────────┘
```

---

**Architecture Version:** 1.0.0
**Last Updated:** February 2026
