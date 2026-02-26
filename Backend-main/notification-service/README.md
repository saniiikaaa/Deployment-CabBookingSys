# Notification Service

A microservice for handling notifications in the Cab Booking System. Supports email, SMS, push notifications, and in-app notifications using Apache Kafka for event-driven architecture.

## Features

- **Event-Driven Architecture**: Consumes events from Kafka topics
- **Multiple Notification Channels**: Email, SMS, Push, In-App
- **Notification Types**:
  - Ride Created
  - Driver Assigned
  - Driver Arrived
  - Ride Started
  - Ride Completed
  - Ride Cancelled
  - Payment Completed
  - Promotional Offers
- **Notification History**: Stores all notifications in database
- **Retry Mechanism**: Automatic retry for failed notifications
- **Service Discovery**: Registered with Eureka Server

## Technology Stack

- Java 21
- Spring Boot 4.0.2
- Spring Cloud (Eureka Client)
- Apache Kafka
- MySQL 8.0
- Spring Mail
- Lombok

## Architecture

```
┌─────────────────┐      ┌──────────────┐      ┌─────────────────────┐
│  Ride Service   │─────>│    Kafka     │─────>│ Notification Service│
└─────────────────┘      │   Topics     │      └─────────────────────┘
                         └──────────────┘               │
┌─────────────────┐             │                       │
│ Payment Service │─────────────┘                       │
└─────────────────┘                                     │
                                                        ▼
                                              ┌──────────────────┐
                                              │  Email/SMS/Push  │
                                              └──────────────────┘
```

## Kafka Topics

| Topic Name | Purpose |
|------------|---------|
| `ride-created-topic` | New ride bookings |
| `driver-assigned-topic` | Driver assignment notifications |
| `ride-updated-topic` | Ride status updates (started, arrived, completed) |
| `ride-cancelled-topic` | Ride cancellations |
| `payment-completed-topic` | Payment confirmations |
| `promotional-offers-topic` | Marketing campaigns |

## Database Schema

### Notifications Table

```sql
CREATE TABLE notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    recipient VARCHAR(255) NOT NULL,
    type VARCHAR(50) NOT NULL,
    channel VARCHAR(50) NOT NULL,
    subject VARCHAR(500) NOT NULL,
    message TEXT NOT NULL,
    status VARCHAR(50) NOT NULL,
    error_message VARCHAR(500),
    ride_id BIGINT,
    driver_id BIGINT,
    created_at TIMESTAMP NOT NULL,
    sent_at TIMESTAMP
);
```

## Configuration

### application.yml

```yaml
server:
  port: 8087

spring:
  application:
    name: notification-service
  
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: notification-service-group
  
  mail:
    host: smtp.gmail.com
    port: 587
    username: your-email@gmail.com
    password: your-app-password

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_DATASOURCE_URL` | MySQL connection URL | `jdbc:mysql://localhost:3313/notification_db` |
| `SPRING_DATASOURCE_USERNAME` | Database username | `root` |
| `SPRING_DATASOURCE_PASSWORD` | Database password | `123456` |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka server address | `localhost:9092` |
| `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` | Eureka server URL | `http://localhost:8761/eureka/` |
| `MAIL_HOST` | SMTP server host | `smtp.gmail.com` |
| `MAIL_PORT` | SMTP server port | `587` |
| `MAIL_USERNAME` | Email account | - |
| `MAIL_PASSWORD` | Email password/app password | - |
| `SMS_ENABLED` | Enable SMS notifications | `false` |
| `SMS_PROVIDER` | SMS provider (twilio, aws-sns) | `twilio` |

## API Endpoints

### Get User Notifications
```http
GET /api/notifications/user/{userId}
```

### Get Ride Notifications
```http
GET /api/notifications/ride/{rideId}
```

### Retry Failed Notifications
```http
POST /api/notifications/retry-failed
```

## Running Locally

### Prerequisites
- Java 21
- Maven 3.9+
- MySQL 8.0
- Apache Kafka
- Zookeeper

### Steps

1. **Start MySQL**
```bash
docker run -d --name mysql-notification \
  -e MYSQL_ROOT_PASSWORD=123456 \
  -e MYSQL_DATABASE=notification_db \
  -p 3313:3306 \
  mysql:8.0
```

2. **Start Zookeeper**
```bash
docker run -d --name zookeeper \
  -p 2181:2181 \
  confluentinc/cp-zookeeper:7.5.0 \
  -e ZOOKEEPER_CLIENT_PORT=2181
```

3. **Start Kafka**
```bash
docker run -d --name kafka \
  -p 9092:9092 \
  -e KAFKA_ZOOKEEPER_CONNECT=localhost:2181 \
  -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 \
  confluentinc/cp-kafka:7.5.0
```

4. **Build and Run**
```bash
mvn clean install
mvn spring-boot:run
```

## Running with Docker

### Build Image
```bash
docker build -t notification-service:latest .
```

### Run Container
```bash
docker run -d \
  --name notification-service \
  -p 8087:8087 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://mysql-notification:3306/notification_db \
  -e KAFKA_BOOTSTRAP_SERVERS=kafka:29092 \
  -e EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka/ \
  notification-service:latest
```

## Running with Docker Compose

```bash
cd Backend-main
docker-compose up -d notification-service
```

## Email Setup (Gmail)

1. Enable 2-Step Verification in your Google Account
2. Generate an App Password:
   - Go to: https://myaccount.google.com/apppasswords
   - Select "Mail" and your device
   - Copy the generated password
3. Set environment variables:
```bash
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=generated-app-password
```

## SMS Setup (Optional)

### Twilio
```bash
SMS_ENABLED=true
SMS_PROVIDER=twilio
SMS_ACCOUNT_SID=your-account-sid
SMS_AUTH_TOKEN=your-auth-token
SMS_FROM_NUMBER=+1234567890
```

## Integration with Other Services

See [KAFKA_PRODUCER_EXAMPLE.md](./KAFKA_PRODUCER_EXAMPLE.md) for detailed integration guide.

### Quick Example

```java
// In Ride Service
@Autowired
private KafkaTemplate<String, Object> kafkaTemplate;

public void createRide(Ride ride) {
    // Save ride
    rideRepository.save(ride);
    
    // Publish event
    RideEventDto event = new RideEventDto();
    event.setRideId(ride.getId());
    event.setUserEmail(ride.getUserEmail());
    // ... set other fields
    
    kafkaTemplate.send("ride-created-topic", event);
}
```

## Monitoring

### Check Service Health
```bash
curl http://localhost:8087/actuator/health
```

### View Kafka Consumer Groups
```bash
docker exec -it kafka kafka-consumer-groups \
  --bootstrap-server localhost:9092 \
  --list
```

### Monitor Topic Messages
```bash
docker exec -it kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic ride-created-topic \
  --from-beginning
```

## Testing

### Send Test Event to Kafka
```bash
docker exec -it kafka kafka-console-producer \
  --bootstrap-server localhost:9092 \
  --topic ride-created-topic

# Then paste JSON:
{"rideId":1,"userId":1,"userEmail":"test@example.com","pickupLocation":"Location A","dropLocation":"Location B","rideStatus":"PENDING"}
```

## Troubleshooting

### Kafka Connection Issues
- Ensure Kafka and Zookeeper are running
- Check `KAFKA_BOOTSTRAP_SERVERS` configuration
- Verify network connectivity between services

### Email Not Sending
- Verify Gmail App Password is correct
- Check SMTP settings
- Review application logs for errors

### Database Connection Issues
- Ensure MySQL is running
- Verify database credentials
- Check if `notification_db` database exists

## Future Enhancements

- [ ] Push notification support (FCM, APNs)
- [ ] In-app notification system
- [ ] SMS provider integration (Twilio, AWS SNS)
- [ ] Notification templates management
- [ ] User notification preferences
- [ ] Batch notification processing
- [ ] Notification analytics dashboard
- [ ] Multi-language support

## License

Part of the Cab Booking System microservices architecture.
