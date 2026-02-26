# API Gateway

A Spring Cloud Gateway application that routes requests to multiple microservices.

## Overview

This API Gateway serves as the entry point for the cab booking system, routing incoming requests to the appropriate microservices:

- **Fare Service**: http://localhost:8085
- **Payment Service**: http://localhost:8086
- **Ride Service**: http://localhost:8083
- **User Service**: http://localhost:8082

## Routes Configuration

The gateway is configured with the following routes:

| Service | Path | Port |
|---------|------|------|
| Fare Service | `/api/fare/**` | 8085 |
| Payment Service | `/api/payments/**` | 8086 |
| Ride Service | `/rides/**` | 8083 |
| User Service | `/users/**` | 8082 |

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher
- Eureka Server running on localhost:8761

### Running the Application

```bash
mvn spring-boot:run
```

The gateway will start on port **8056**.

### Building the Project

```bash
mvn clean install
```

## Service URLs

The gateway will be available at: `http://localhost:8056`

Example requests:
- Fare API: `http://localhost:8056/api/fare/...`
- Payment API: `http://localhost:8056/api/payments/...`
- Ride API: `http://localhost:8056/rides/...`
- User API: `http://localhost:8056/users/...`

## Configuration

Key configuration in `application.yml`:
- Gateway port: `8056`
- Eureka enabled: `true`
- All traffic is routed with `StripPrefix=1` filter (removes `/api` prefix)

## Health Check

Access the health endpoint:
```
http://localhost:8056/actuator/health
```

## Architecture

```
Client Requests
     ↓
API Gateway (8056)
     ↓
Routes to Microservices
     ├─ Fare Service (8085)
     ├─ Payment Service (8086)
     ├─ Ride Service (8083)
     └─ User Service (8082)
```
