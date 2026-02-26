package com.rideMgmt.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * REST client for communicating with Routing Service
 * Calls routing service to calculate optimal routes and distances
 */
@Component
public class RoutingServiceClient {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${routing-service.url:http://localhost:8098}")
    private String routingServiceUrl;

    /**
     * Call routing service to calculate optimal route for a given ride
     * This fetches the ride details, calculates the optimal distance,
     * and returns the route response
     *
     * @param rideId The ride ID to calculate route for
     * @return RouteResponse with optimal distance and route information
     */
    public RouteResponse calculateOptimalRoute(Long rideId) {
        try {
            // The Routing Service has context-path=/api/v1 and controller mapping=/routes
            // So full path is: /api/v1/routes/calculate/byRideId
            String url = routingServiceUrl + "/api/v1/routes/calculate/byRideId";

            // Create request payload
            CalculateByRideRequest request = new CalculateByRideRequest(String.valueOf(rideId));

            // Create headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Create entity with body and headers
            HttpEntity<CalculateByRideRequest> entity = new HttpEntity<>(request, headers);

            System.out.println("\n=== CALLING ROUTING SERVICE ===");
            System.out.println("URL: " + url);
            System.out.println("Ride ID: " + rideId);

            // Send POST request to routing service
            ResponseEntity<RouteResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, RouteResponse.class);

            if (response.getBody() != null) {
                System.out.println("✅ Received optimal distance: " + response.getBody().getTotalDistance() + " km");
                System.out.println("Route ID: " + response.getBody().getRouteId());
                System.out.println("Estimated Duration: " + response.getBody().getEstimatedDuration() + " sec");
                System.out.println("=============================\n");
                return response.getBody();
            }
        } catch (Exception e) {
            System.err.println("\n❌ ERROR CALLING ROUTING SERVICE!");
            System.err.println("Ride ID: " + rideId);
            System.err.println("Error Message: " + e.getMessage());
            System.err.println("=============================\n");
        }
        return null;
    }

    /**
     * DTO for requesting route calculation by ride ID
     */
    public static class CalculateByRideRequest {
        private String rideId;

        public CalculateByRideRequest() {}

        public CalculateByRideRequest(String rideId) {
            this.rideId = rideId;
        }

        public String getRideId() {
            return rideId;
        }

        public void setRideId(String rideId) {
            this.rideId = rideId;
        }
    }

    /**
     * DTO for route response from routing service
     */
    public static class RouteResponse {
        private String rideId;
        private String routeId;
        private Double totalDistance;
        private Long estimatedDuration;
        private String estimatedArrivalTime;
        private String appliedPreference;
        private Boolean highwaysUsed;
        private Object routePoints;
        private String calculatedAt;

        // Getters and Setters
        public String getRideId() {
            return rideId;
        }

        public void setRideId(String rideId) {
            this.rideId = rideId;
        }

        public String getRouteId() {
            return routeId;
        }

        public void setRouteId(String routeId) {
            this.routeId = routeId;
        }

        public Double getTotalDistance() {
            return totalDistance;
        }

        public void setTotalDistance(Double totalDistance) {
            this.totalDistance = totalDistance;
        }

        public Long getEstimatedDuration() {
            return estimatedDuration;
        }

        public void setEstimatedDuration(Long estimatedDuration) {
            this.estimatedDuration = estimatedDuration;
        }

        public String getEstimatedArrivalTime() {
            return estimatedArrivalTime;
        }

        public void setEstimatedArrivalTime(String estimatedArrivalTime) {
            this.estimatedArrivalTime = estimatedArrivalTime;
        }

        public String getAppliedPreference() {
            return appliedPreference;
        }

        public void setAppliedPreference(String appliedPreference) {
            this.appliedPreference = appliedPreference;
        }

        public Boolean getHighwaysUsed() {
            return highwaysUsed;
        }

        public void setHighwaysUsed(Boolean highwaysUsed) {
            this.highwaysUsed = highwaysUsed;
        }

        public Object getRoutePoints() {
            return routePoints;
        }

        public void setRoutePoints(Object routePoints) {
            this.routePoints = routePoints;
        }

        public String getCalculatedAt() {
            return calculatedAt;
        }

        public void setCalculatedAt(String calculatedAt) {
            this.calculatedAt = calculatedAt;
        }
    }
}
