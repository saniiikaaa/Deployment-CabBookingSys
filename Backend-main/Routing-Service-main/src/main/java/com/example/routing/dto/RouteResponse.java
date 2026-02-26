package com.example.routing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for route response containing optimized route details with integrated fare information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RouteResponse {
    
    private String rideId;
    
    // Route details
    private String routeId;  // Unique route identifier
    private List<RoutePoint> routePoints;  // Waypoints of the route
    
    // Distance and duration
    private Double totalDistance;  // in kilometers
    private Long estimatedDuration;  // in seconds
    private LocalDateTime estimatedArrivalTime;
    
    // Traffic and road conditions
    private String trafficCondition;  // LIGHT, MODERATE, HEAVY
    private Integer congestionLevel;  // 0-100 percentage
    
    // Fare information (integrated from Fare Service)
    private FareInfo fareInfo;  // Fare details for the route
    
    // Route preferences applied
    private String appliedPreference;
    
    // Metadata
    private LocalDateTime calculatedAt;
    private String mapUrl;  // For visualization
    
    /**
     * Inner class to hold fare information
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FareInfo {
        private String billId;
        private Double baseFare;
        private Double distanceFare;
        private Double timeFare;
        private Double surgeMultiplier;
        private Double totalFare;
        private String receiptText;
        private LocalDateTime generatedAt;
    }
    
}
