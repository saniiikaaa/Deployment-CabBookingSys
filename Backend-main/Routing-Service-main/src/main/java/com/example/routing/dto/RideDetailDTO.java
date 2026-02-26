package com.example.routing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Ride Details Data Transfer Object
 * Response from Ride Service containing ride information with locations
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RideDetailDTO {
    
    private String rideId;
    private String customerId;
    private String driverId;
    
    // Location information from Ride Service
    private LocationDTO pickupLocation;
    private LocationDTO dropoffLocation;
    
    // Ride metadata
    private String rideType;  // ECONOMY, PREMIUM, SHARED
    private String status;
    private Double fare;
    private Double distanceKm;
    private Long estimatedDurationSeconds;
}
