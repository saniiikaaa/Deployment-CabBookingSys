package com.notification.kafka;

import com.notification.model.NotificationChannel;
import com.notification.model.NotificationType;
import com.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {
    
    private final NotificationService notificationService;
    
    @KafkaListener(topics = "${kafka.topics.ride-created}", groupId = "notification-service-group")
    public void consumeRideCreated(Map<String, Object> event) {
        log.info("Received ride created event: {}", event);
        
        try {
            Long rideId = getLong(event, "rideId");
            Long userId = getLong(event, "userId");
            String userEmail = getString(event, "userEmail");
            String pickupLocation = getString(event, "pickupLocation");
            String dropLocation = getString(event, "dropLocation");
            String rideStatus = getString(event, "rideStatus");
            
            String subject = "Ride Booking Confirmed";
            String message = String.format(
                    "Dear Customer,\n\nYour ride has been booked successfully!\n\n" +
                    "Ride ID: %d\n" +
                    "Pickup: %s\n" +
                    "Drop: %s\n" +
                    "Status: %s\n\n" +
                    "We are finding a driver for you. You will be notified once a driver is assigned.\n\n" +
                    "Thank you for choosing our service!",
                    rideId,
                    pickupLocation,
                    dropLocation,
                    rideStatus
            );
            
            notificationService.createAndSendNotification(
                    userId,
                    userEmail,
                    NotificationType.RIDE_CREATED,
                    NotificationChannel.EMAIL,
                    subject,
                    message,
                    rideId,
                    null
            );
            
            log.info("Notification sent successfully for ride: {}", rideId);
        } catch (Exception e) {
            log.error("Error processing ride created event: {}", e.getMessage(), e);
            // Don't rethrow - acknowledge the message to prevent infinite retry
        }
    }
    
    @KafkaListener(topics = "${kafka.topics.user-registered:user-registered-topic}", groupId = "notification-service-group")
    public void consumeUserRegistered(Map<String, Object> event) {
        log.info("Received user registered event: {}", event);
        
        try {
            Long userId = getLong(event, "userId");
            String name = getString(event, "name");
            String email = getString(event, "email");
            
            String subject = "Welcome to CabBooking!";
            String message = String.format(
                    "Dear %s,\n\n" +
                    "Welcome to CabBooking! Your account has been successfully created.\n\n" +
                    "You can now:\n" +
                    "- Book rides instantly\n" +
                    "- Track your rides in real-time\n" +
                    "- View your ride history\n" +
                    "- Manage your profile\n\n" +
                    "Thank you for choosing CabBooking. We look forward to serving you!\n\n" +
                    "Best regards,\n" +
                    "The CabBooking Team",
                    name
            );
            
            notificationService.createAndSendNotification(
                    userId,
                    email,
                    NotificationType.USER_REGISTERED,
                    NotificationChannel.EMAIL,
                    subject,
                    message,
                    null,
                    null
            );
            
            log.info("Welcome notification sent successfully for user: {}", userId);
        } catch (Exception e) {
            log.error("Error processing user registered event: {}", e.getMessage(), e);
            // Don't rethrow - acknowledge the message to prevent infinite retry
        }
    }
    
    @KafkaListener(topics = "${kafka.topics.driver-assigned}", groupId = "notification-service-group")
    public void consumeDriverAssigned(Map<String, Object> event) {
        log.info("Received driver assigned event: {}", event);
        
        try {
            Long rideId = getLong(event, "rideId");
            Long driverId = getLong(event, "driverId");
            String driverEmail = getString(event, "driverEmail");
            String pickupLocation = getString(event, "pickupLocation");
            String dropLocation = getString(event, "dropLocation");
            String rideType = getString(event, "rideType");
            Double fare = getDouble(event, "fare");
            
            String subject = "New Ride Request Assigned";
            String message = String.format(
                    "Dear Driver,\n\n" +
                    "You have been assigned a new ride!\n\n" +
                    "Ride ID: %d\n" +
                    "Pickup: %s\n" +
                    "Drop: %s\n" +
                    "Ride Type: %s\n" +
                    "Fare: $%.2f\n\n" +
                    "Please accept the ride and navigate to the pickup location.\n\n" +
                    "Thank you!",
                    rideId,
                    pickupLocation,
                    dropLocation,
                    rideType != null ? rideType : "Standard",
                    fare != null ? fare : 0.0
            );
            
            notificationService.createAndSendNotification(
                    driverId,
                    driverEmail,
                    NotificationType.DRIVER_ASSIGNED,
                    NotificationChannel.EMAIL,
                    subject,
                    message,
                    rideId,
                    null
            );
            
            log.info("Driver notification sent successfully for ride: {}", rideId);
        } catch (Exception e) {
            log.error("Error processing driver assigned event: {}", e.getMessage(), e);
        }
    }
    
    @KafkaListener(topics = "payment-completed-topic", groupId = "notification-service-group")
    public void consumePaymentCompleted(Map<String, Object> event) {
        log.info("📩 Received payment-completed event: {}", event);
        
        try {
            Long paymentId = getLong(event, "paymentId");
            String rideId = getString(event, "rideId");
            Long userId = getLong(event, "userId");
            String driverId = getString(event, "driverId");
            Double amount = getDouble(event, "amount");
            String status = getString(event, "status");
            
            // Send notification to driver
            if (driverId != null) {
                String driverEmail = "driver" + driverId + "@example.com"; // TODO: Fetch from User Service
                Long driverUserId = Long.parseLong(driverId);
                
                String subject = "Payment Received";
                String message = String.format(
                        "Dear Driver,\n\n" +
                        "Payment has been received for your completed ride!\n\n" +
                        "Ride ID: %s\n" +
                        "Payment Amount: ₹%.2f\n" +
                        "Payment Status: %s\n" +
                        "Customer ID: %d\n\n" +
                        "The payment has been successfully processed and will be credited to your account.\n\n" +
                        "Thank you for your service!",
                        rideId,
                        amount,
                        status,
                        userId
                );
                
                notificationService.createAndSendNotification(
                        driverUserId,
                        driverEmail,
                        NotificationType.PAYMENT_COMPLETED,
                        NotificationChannel.EMAIL,
                        subject,
                        message,
                        Long.parseLong(rideId),
                        null
                );
                
                log.info("✅ Payment notification sent to driver: driverId={}, paymentId={}", 
                        driverId, paymentId);
            }
            
        } catch (Exception e) {
            log.error("❌ Error processing payment-completed event: {}", e.getMessage(), e);
        }
    }
    
    // Helper methods to safely extract values from Map
    private Long getLong(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return Long.parseLong(value.toString());
    }
    
    private String getString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }
    
    private Double getDouble(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return Double.parseDouble(value.toString());
    }
}
