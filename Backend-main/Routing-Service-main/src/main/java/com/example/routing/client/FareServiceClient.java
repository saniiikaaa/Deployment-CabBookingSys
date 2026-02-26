package com.example.routing.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

/**
 * Dedicated client for Cab-Fare Service integration
 * Handles all communication with the Fare Service microservice
 */
@Component
public class FareServiceClient {
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Value("${fare-service.url:http://localhost:8085}")
    private String fareServiceUrl;
    
    /**
     * Get fare estimate from Fare Service
     * 
     * @param distanceKm Distance in kilometers
     * @param durationMinutes Duration in minutes
     * @param isPeakHour Whether it's peak hour for surge pricing
     * @return FareEstimate object with fare breakdown
     */
    public FareEstimate calculateFare(double distanceKm, double durationMinutes, boolean isPeakHour) {
        try {
            String url = fareServiceUrl + "/api/fare/calculate";
            FareCalculationRequest request = new FareCalculationRequest(distanceKm, durationMinutes, isPeakHour);
            return restTemplate.postForObject(url, request, FareEstimate.class);
        } catch (Exception e) {
            System.err.println("Failed to fetch fare from Fare Service: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Estimate fare for a specific pickup and dropoff location
     * 
     * @param pickupLocation Pickup location name/address
     * @param dropLocation Dropoff location name/address
     * @param distanceKm Distance in kilometers
     * @param durationMinutes Duration in minutes
     * @param isPeakHour Whether it's peak hour
     * @return FareEstimate object
     */
    public FareEstimate estimateFare(String pickupLocation, String dropLocation, 
                                    double distanceKm, double durationMinutes, boolean isPeakHour) {
        try {
            String url = fareServiceUrl + "/api/fare/calculate";
            FareCalculationRequest request = new FareCalculationRequest(
                pickupLocation, dropLocation, distanceKm, durationMinutes, isPeakHour);
            return restTemplate.postForObject(url, request, FareEstimate.class);
        } catch (Exception e) {
            System.err.println("Failed to estimate fare: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Finalize bill for a completed ride
     * 
     * @param distanceKm Distance in kilometers
     * @param durationMinutes Duration in minutes
     * @param isPeakHour Whether it was peak hour
     * @return Bill object with final fare
     */
    public FareBill finalizeBill(double distanceKm, double durationMinutes, boolean isPeakHour) {
        try {
            String url = fareServiceUrl + "/api/fare/bill";
            FareCalculationRequest request = new FareCalculationRequest(distanceKm, durationMinutes, isPeakHour);
            return restTemplate.postForObject(url, request, FareBill.class);
        } catch (Exception e) {
            System.err.println("Failed to finalize bill: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * DTO for Fare Service request
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FareCalculationRequest {
        private String pickupLocation;
        private String dropLocation;
        private double distanceKm;
        private double durationMinutes;
        private boolean peakHour;
        
        // Constructor with minimal params
        public FareCalculationRequest(double distanceKm, double durationMinutes, boolean peakHour) {
            this.distanceKm = distanceKm;
            this.durationMinutes = durationMinutes;
            this.peakHour = peakHour;
        }
    }
    
    /**
     * DTO for Fare Service response - Estimate
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FareEstimate {
        private String billId;
        private Double baseFare;
        private Double distanceFare;
        private Double timeFare;
        private Double surgeMultiplier;
        private Double totalFare;
        private String receiptText;
        private LocalDateTime generatedAt;
    }
    
    /**
     * DTO for Fare Service response - Final Bill
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FareBill {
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
