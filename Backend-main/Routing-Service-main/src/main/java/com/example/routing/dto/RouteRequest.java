package com.example.routing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for route request from clients
 * Supports both legacy format (pickup/dropoff as strings) and new format (LocationDTO with coordinates)
 * When using LocationDTO, coordinates are used directly
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RouteRequest {
    
    private String rideId;  // Unique ride identifier
    
    // Method 1: Using LocationDTO (Recommended) - Direct latitude/longitude
    private LocationDTO pickupLocation;
    private LocationDTO dropoffLocation;
    
    // Method 2: Legacy support - Direct coordinates
    private Double pickupLatitude;
    private Double pickupLongitude;
    private String pickupAddress;
    
    private Double dropoffLatitude;
    private Double dropoffLongitude;
    private String dropoffAddress;
    
    // Ride specific details
    private String rideType;  // ECONOMY, PREMIUM, SHARED
    
    // Driver location (optional, for proximity calculations)
    private String driverId;
    private LocationDTO driverLocation;
    
    /**
     * Get pickup coordinates, supporting both legacy and new formats
     */
    public Double[] getPickupCoordinates() {
        if (pickupLocation != null && pickupLocation.isValid()) {
            return new Double[]{pickupLocation.getLatitude(), pickupLocation.getLongitude()};
        }
        return new Double[]{pickupLatitude, pickupLongitude};
    }
    
    /**
     * Get dropoff coordinates, supporting both legacy and new formats
     */
    public Double[] getDropoffCoordinates() {
        if (dropoffLocation != null && dropoffLocation.isValid()) {
            return new Double[]{dropoffLocation.getLatitude(), dropoffLocation.getLongitude()};
        }
        return new Double[]{dropoffLatitude, dropoffLongitude};
    }
}
