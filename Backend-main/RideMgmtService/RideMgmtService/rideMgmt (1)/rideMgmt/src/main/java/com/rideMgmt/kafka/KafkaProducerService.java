package com.rideMgmt.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class KafkaProducerService {
    
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @Value("${kafka.topics.ride-created:ride-created-topic}")
    private String rideCreatedTopic;
    
    @Value("${kafka.topics.ride-updated:ride-updated-topic}")
    private String rideUpdatedTopic;
    
    @Value("${kafka.topics.ride-cancelled:ride-cancelled-topic}")
    private String rideCancelledTopic;
    
    @Value("${kafka.topics.driver-assigned:driver-assigned-topic}")
    private String driverAssignedTopic;
    
    // Constructor with logging
    public KafkaProducerService(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        log.info("✅ KafkaProducerService CREATED successfully with KafkaTemplate!");
    }
    
    public void sendRideCreatedEvent(Long rideId, Long userId, String userEmail, 
                                     String pickupLocation, String dropLocation, 
                                     String rideStatus, Double fare) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("rideId", rideId);
            event.put("userId", userId);
            event.put("userEmail", userEmail);
            event.put("pickupLocation", pickupLocation);
            event.put("dropLocation", dropLocation);
            event.put("rideStatus", rideStatus);
            event.put("fare", fare);
            event.put("timestamp", System.currentTimeMillis());
            
            kafkaTemplate.send(rideCreatedTopic, rideId.toString(), event);
            log.info("Sent ride created event for ride: {}", rideId);
        } catch (Exception e) {
            log.error("Error sending ride created event: {}", e.getMessage(), e);
        }
    }
    
    public void sendRideUpdatedEvent(Long rideId, Long userId, String rideStatus, String updateType) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("rideId", rideId);
            event.put("userId", userId);
            event.put("rideStatus", rideStatus);
            event.put("updateType", updateType);
            event.put("timestamp", System.currentTimeMillis());
            
            kafkaTemplate.send(rideUpdatedTopic, rideId.toString(), event);
            log.info("Sent ride updated event for ride: {}", rideId);
        } catch (Exception e) {
            log.error("Error sending ride updated event: {}", e.getMessage(), e);
        }
    }
    
    public void sendRideCancelledEvent(Long rideId, Long userId, String reason) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("rideId", rideId);
            event.put("userId", userId);
            event.put("reason", reason);
            event.put("timestamp", System.currentTimeMillis());
            
            kafkaTemplate.send(rideCancelledTopic, rideId.toString(), event);
            log.info("Sent ride cancelled event for ride: {}", rideId);
        } catch (Exception e) {
            log.error("Error sending ride cancelled event: {}", e.getMessage(), e);
        }
    }
    
    public void sendDriverAssignedEvent(Long rideId, Long userId, Long driverId, 
                                       String driverEmail, String pickupLocation, 
                                       String dropLocation, String rideType, Double fare) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("rideId", rideId);
            event.put("userId", userId);
            event.put("driverId", driverId);
            event.put("driverEmail", driverEmail);
            event.put("pickupLocation", pickupLocation);
            event.put("dropLocation", dropLocation);
            event.put("rideType", rideType);
            event.put("fare", fare);
            event.put("timestamp", System.currentTimeMillis());
            
            kafkaTemplate.send(driverAssignedTopic, rideId.toString(), event);
            log.info("Sent driver assigned event for ride: {} to driver: {}", rideId, driverId);
        } catch (Exception e) {
            log.error("Error sending driver assigned event: {}", e.getMessage(), e);
        }
    }
}
