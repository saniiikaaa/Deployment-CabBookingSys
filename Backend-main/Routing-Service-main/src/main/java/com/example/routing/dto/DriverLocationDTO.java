package com.example.routing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Driver Location Data Transfer Object
 * Response from Cab Service containing driver location
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverLocationDTO {
    
    private String driverId;
    private String driverName;
    private LocationDTO currentLocation;
    private Double rating;
    private String status;  // AVAILABLE, ON_TRIP, OFFLINE
    private Long lastLocationUpdate;  // Timestamp
    private String vehicleNumber;
    private String vehicleType;  // SEDAN, SUV, PREMIUM
}
