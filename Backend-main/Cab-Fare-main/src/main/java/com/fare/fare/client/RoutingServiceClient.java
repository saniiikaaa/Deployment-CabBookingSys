package com.fare.fare.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Client for integrating with Routing Service
 * Fetches optimal route distance and duration for fare calculation
 */
@Component
public class RoutingServiceClient {
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Value("${app.routing-service.url:http://localhost:8098}")
    private String routingServiceUrl;
    
    /**
     * Get optimal distance and duration from Routing Service
     * 
     * @param rideId Ride identifier
     * @param pickupLatitude Pickup latitude
     * @param pickupLongitude Pickup longitude
     * @param dropoffLatitude Dropoff latitude
     * @param dropoffLongitude Dropoff longitude
     * @return RouteData containing distance and duration
     */
    public RouteData calculateOptimalDistance(String rideId, 
                                             double pickupLatitude, 
                                             double pickupLongitude,
                                             double dropoffLatitude, 
                                             double dropoffLongitude) {
        try {
            String url = routingServiceUrl + "/api/v1/routes/calculate";
            
            RouteRequest request = new RouteRequest();
            request.setRideId(rideId);
            request.setPickupLatitude(pickupLatitude);
            request.setPickupLongitude(pickupLongitude);
            request.setDropoffLatitude(dropoffLatitude);
            request.setDropoffLongitude(dropoffLongitude);
            request.setPreferredRoute("FASTEST");
            
            RouteResponse response = restTemplate.postForObject(url, request, RouteResponse.class);
            
            if (response != null) {
                RouteData routeData = new RouteData();
                routeData.setDistance(response.getTotalDistance());
                routeData.setDurationSeconds(response.getEstimatedDuration());
                routeData.setRouteId(response.getRouteId());
                return routeData;
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch route data from Routing Service: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Request DTO for Routing Service
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RouteRequest {
        private String rideId;
        private Double pickupLatitude;
        private Double pickupLongitude;
        private Double dropoffLatitude;
        private Double dropoffLongitude;
        private String preferredRoute;
    }
    
    /**
     * Response DTO from Routing Service
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RouteResponse {
        private String rideId;
        private String routeId;
        private List<Object> routePoints;
        private Double totalDistance;
        private Long estimatedDuration;
        private LocalDateTime estimatedArrivalTime;
        private String appliedPreference;
        private Boolean highwaysUsed;
        private LocalDateTime calculatedAt;
        private Object fareInfo;
    }
    
    /**
     * DTO containing route distance and duration for fare calculation
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RouteData {
        private Double distance;  // Distance in kilometers
        private Long durationSeconds;  // Duration in seconds
        private String routeId;  // Route ID from Routing Service
    }
}
