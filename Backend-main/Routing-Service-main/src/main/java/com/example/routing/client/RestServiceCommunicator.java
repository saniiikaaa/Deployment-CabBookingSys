package com.example.routing.client;

import com.example.routing.dto.RideDetailDTO;
import com.example.routing.dto.LocationDTO;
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
 * REST client for communicating with other microservices
 */
@Component
public class RestServiceCommunicator {
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Value("${ride-service.url:http://localhost:8083}")
    private String rideServiceUrl;
    
    @Value("${cab-service.url:http://localhost:8083}")
    private String cabServiceUrl;
    
    @Value("${notification-service.url:http://localhost:8085}")
    private String notificationServiceUrl;
    
    @Value("${fare-service.url:http://localhost:8085}")
    private String fareServiceUrl;
    
    
    /**
     * Get ride details from Ride Service (RideMgmtService)
     * Fetches ride details by rideId and converts to RideDetailDTO
     */
    public RideDetailDTO getRideDetails(Long rideId) {
        try {
            String url = rideServiceUrl + "/rides/" + rideId;
            RideMgmtRideResponse rideResponse = restTemplate.getForObject(url, RideMgmtRideResponse.class);
            if (rideResponse != null) {
                return convertToRideDetailDTO(rideResponse);
            }
        } catch (Exception e) {
            System.err.println("Error fetching ride details: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Convert RideMgmtService response (with direct lat/lng) to RideDetailDTO (with LocationDTO)
     */
    private RideDetailDTO convertToRideDetailDTO(RideMgmtRideResponse rideResponse) {
        RideDetailDTO dto = new RideDetailDTO();
        dto.setRideId(String.valueOf(rideResponse.getId()));
        dto.setCustomerId(rideResponse.getCustomerId());
        dto.setDriverId(rideResponse.getDriverId());
        
        // Convert pickup coordinates
        if (rideResponse.getPickupLatitude() != null && rideResponse.getPickupLongitude() != null) {
            dto.setPickupLocation(new LocationDTO(
                rideResponse.getPickupLatitude(),
                rideResponse.getPickupLongitude(),
                rideResponse.getPickupLocation()
            ));
        }
        
        // Convert dropoff coordinates
        if (rideResponse.getDropoffLatitude() != null && rideResponse.getDropoffLongitude() != null) {
            dto.setDropoffLocation(new LocationDTO(
                rideResponse.getDropoffLatitude(),
                rideResponse.getDropoffLongitude(),
                rideResponse.getDropLocation()
            ));
        }
        
        dto.setRideType(rideResponse.getRideType());
        dto.setStatus(rideResponse.getStatus());
        dto.setFare(rideResponse.getFare());
        dto.setDistanceKm(rideResponse.getDistanceKm());
        dto.setEstimatedDurationSeconds(rideResponse.getEstimatedDurationSeconds());
        
        return dto;
    }
    
    /**
     * Update ride route information (called after route calculation)
     * Updates the ride with routeId, distance, and estimated duration
     */
    public void updateRideRouteInfo(Long rideId, String routeId, Long estimatedDurationSeconds, Double distanceKm) {
        try {
            String url = rideServiceUrl + "/rides/" + rideId + "/route";
            RouteUpdateDto updateDto = new RouteUpdateDto(routeId, estimatedDurationSeconds, distanceKm);
            
            System.out.println("\n=== PATCHING RIDE ROUTE INFO ===");
            System.out.println("URL: " + url);
            System.out.println("RouteId: " + routeId);
            System.out.println("Distance: " + distanceKm + " km");
            System.out.println("Duration: " + estimatedDurationSeconds + " sec");
            
            // Create headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // Create entity with body and headers
            HttpEntity<RouteUpdateDto> entity = new HttpEntity<>(updateDto, headers);
            
            // Send PATCH request using exchange
            ResponseEntity<Object> response = restTemplate.exchange(url, HttpMethod.PATCH, entity, Object.class);
            
            System.out.println("✅ PATCH Request Status: " + response.getStatusCode());
            System.out.println("✅ Successfully sent update to RideMgmtService");
            System.out.println("Response Body: " + response.getBody());
            System.out.println("===================================\n");
            
        } catch (Exception e) {
            System.err.println("\n❌ ERROR PATCHING RIDE ROUTE INFO!");
            System.err.println("Ride ID: " + rideId);
            System.err.println("Error Message: " + e.getMessage());
            System.err.println("Error Type: " + e.getClass().getSimpleName());
            e.printStackTrace();
            System.err.println("===================================\n");
        }
    }
    
    /**
     * Get driver location from Cab Service
     */
    public String getDriverLocation(String driverId) {
        try {
            String url = cabServiceUrl + "/api/v1/cabs/drivers/" + driverId + "/location";
            return restTemplate.getForObject(url, String.class);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Get available cabs from Cab Service
     */
    public String getAvailableCabs() {
        try {
            String url = cabServiceUrl + "/api/v1/cabs/available";
            return restTemplate.getForObject(url, String.class);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Notify driver about route update
     */
    public void notifyDriver(String rideId, String message) {
        try {
            String url = notificationServiceUrl + "/api/v1/notifications/rides/" + rideId + "/driver";
            NotificationMessage notification = new NotificationMessage(message);
            restTemplate.postForObject(url, notification, String.class);
        } catch (Exception e) {
            // Handle silently
        }
    }
    
    /**
     * Notify customer about route update
     */
    public void notifyCustomer(String rideId, String message) {
        try {
            String url = notificationServiceUrl + "/api/v1/notifications/rides/" + rideId + "/customer";
            NotificationMessage notification = new NotificationMessage(message);
            restTemplate.postForObject(url, notification, String.class);
        } catch (Exception e) {
            // Handle silently
        }
    }
    
    /**
     * DTO for updating ride route information in RideMgmtService
     */
    public static class RouteUpdateDto {
        public String routeId;
        public Long estimatedDurationSeconds;
        public Double distanceKm;
        
        public RouteUpdateDto() {}
        
        public RouteUpdateDto(String routeId, Long estimatedDurationSeconds, Double distanceKm) {
            this.routeId = routeId;
            this.estimatedDurationSeconds = estimatedDurationSeconds;
            this.distanceKm = distanceKm;
        }
        
        public String getRouteId() {
            return routeId;
        }
        
        public void setRouteId(String routeId) {
            this.routeId = routeId;
        }
        
        public Long getEstimatedDurationSeconds() {
            return estimatedDurationSeconds;
        }
        
        public void setEstimatedDurationSeconds(Long estimatedDurationSeconds) {
            this.estimatedDurationSeconds = estimatedDurationSeconds;
        }
        
        public Double getDistanceKm() {
            return distanceKm;
        }
        
        public void setDistanceKm(Double distanceKm) {
            this.distanceKm = distanceKm;
        }
    }
    
    /**
     * Simple notification message wrapper
     */
    public static class NotificationMessage {
        public String message;
        
        public NotificationMessage(String message) {
            this.message = message;
        }
    }
    
    /**
     * DTO for RideMgmtService response (with direct lat/lng fields)
     */
    public static class RideMgmtRideResponse {
        private Long id;
        private String customerId;
        private String driverId;
        private String pickupLocation;
        private String dropLocation;
        private Double pickupLatitude;
        private Double pickupLongitude;
        private Double dropoffLatitude;
        private Double dropoffLongitude;
        private String status;
        private String rideType;
        private Double fare;
        private Double distanceKm;
        private Long estimatedDurationSeconds;
        private String routeId;
        
        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getCustomerId() { return customerId; }
        public void setCustomerId(String customerId) { this.customerId = customerId; }
        
        public String getDriverId() { return driverId; }
        public void setDriverId(String driverId) { this.driverId = driverId; }
        
        public String getPickupLocation() { return pickupLocation; }
        public void setPickupLocation(String pickupLocation) { this.pickupLocation = pickupLocation; }
        
        public String getDropLocation() { return dropLocation; }
        public void setDropLocation(String dropLocation) { this.dropLocation = dropLocation; }
        
        public Double getPickupLatitude() { return pickupLatitude; }
        public void setPickupLatitude(Double pickupLatitude) { this.pickupLatitude = pickupLatitude; }
        
        public Double getPickupLongitude() { return pickupLongitude; }
        public void setPickupLongitude(Double pickupLongitude) { this.pickupLongitude = pickupLongitude; }
        
        public Double getDropoffLatitude() { return dropoffLatitude; }
        public void setDropoffLatitude(Double dropoffLatitude) { this.dropoffLatitude = dropoffLatitude; }
        
        public Double getDropoffLongitude() { return dropoffLongitude; }
        public void setDropoffLongitude(Double dropoffLongitude) { this.dropoffLongitude = dropoffLongitude; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public String getRideType() { return rideType; }
        public void setRideType(String rideType) { this.rideType = rideType; }
        
        public Double getFare() { return fare; }
        public void setFare(Double fare) { this.fare = fare; }
        
        public Double getDistanceKm() { return distanceKm; }
        public void setDistanceKm(Double distanceKm) { this.distanceKm = distanceKm; }
        
        public Long getEstimatedDurationSeconds() { return estimatedDurationSeconds; }
        public void setEstimatedDurationSeconds(Long estimatedDurationSeconds) { this.estimatedDurationSeconds = estimatedDurationSeconds; }
        
        public String getRouteId() { return routeId; }
        public void setRouteId(String routeId) { this.routeId = routeId; }
    }
}
