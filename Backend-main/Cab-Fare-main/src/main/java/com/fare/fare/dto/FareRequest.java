package com.fare.fare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for fare request
 * Supports two modes:
 * 1. Coordinate-based: Fare Service calls Routing Service to get optimal distance
 * 2. Distance-based: Direct distance and duration provided (legacy/fallback)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FareRequest {
    // Ride information
    private String rideId;
    private Long userId;
    
    // Location information (for coordinate-based fare calculation)
    private String pickupLocation;
    private String dropLocation;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private Double dropoffLatitude;
    private Double dropoffLongitude;
    
    // Distance/Duration information (for direct fare calculation)
    private Double distanceKm;
    private Double durationMinutes;
    
    // Peak hour indicator
    private boolean peakHour;
    
    /**
     * Check if this request has coordinates for routing integration
     */
    public boolean hasCoordinates() {
        return pickupLatitude != null && pickupLongitude != null 
            && dropoffLatitude != null && dropoffLongitude != null;
    }
    
    /**
     * Check if this request has direct distance information
     */
    public boolean hasDirectDistance() {
        return distanceKm != null && durationMinutes != null;
    }
}
