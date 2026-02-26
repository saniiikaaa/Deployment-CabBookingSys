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
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

/**
 * REST client for communicating with Fare Service
 * Calls fare service to calculate fare for rides
 */
@Component
public class FareServiceClient {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${fare-service.url:http://localhost:8085}")
    private String fareServiceUrl;

    /**
     * Call fare service to calculate fare for a given ride
     * Sends ride details (distance, duration) and gets back fare information
     *
     * @param rideId The ride ID
     * @param userId The user ID
     * @param distanceKm Distance in kilometers
     * @param durationSeconds Duration in seconds
     * @return BillResponse with fare breakdown
     */
    public BillResponse calculateFare(String rideId, Long userId, Double distanceKm, Long durationSeconds) {
        try {
            String url = fareServiceUrl + "/fare/calculate";

            // Calculate duration in minutes
            Double durationMinutes = durationSeconds != null ? durationSeconds / 60.0 : 0.0;

            // Create request payload
            FareRequest fareRequest = new FareRequest();
            fareRequest.setRideId(rideId);
            fareRequest.setUserId(userId);
            fareRequest.setDistanceKm(distanceKm);
            fareRequest.setDurationMinutes(durationMinutes);
            fareRequest.setPeakHour(isPeakHour());

            // Create headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Create entity with body and headers
            HttpEntity<FareRequest> entity = new HttpEntity<>(fareRequest, headers);

            System.out.println("\n=== CALLING FARE SERVICE ===");
            System.out.println("URL: " + url);
            System.out.println("Ride ID: " + rideId);
            System.out.println("Distance: " + distanceKm + " km");
            System.out.println("Duration: " + durationMinutes + " minutes");
            System.out.println("Peak Hour: " + isPeakHour());

            // Send POST request to fare service
            ResponseEntity<BillResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, BillResponse.class);

            if (response.getBody() != null) {
                System.out.println("✅ Calculated Fare: $" + response.getBody().getTotalFare());
                System.out.println("Bill ID: " + response.getBody().getBillId());
                System.out.println("Route ID: " + response.getBody().getRouteId());
                System.out.println("=============================\n");
                return response.getBody();
            }
        } catch (Exception e) {
            System.err.println("\n❌ ERROR CALLING FARE SERVICE!");
            System.err.println("Ride ID: " + rideId);
            System.err.println("Error Message: " + e.getMessage());
            System.err.println("=============================\n");
        }
        return null;
    }
    
    /**
     * Call fare service with complete ride details including locations
     * This version includes pickup and dropoff locations for better fare records
     */
    public BillResponse calculateFareWithLocations(String rideId, Long userId, 
                                                   String pickupLocation, String dropLocation,
                                                   Double distanceKm, Long durationSeconds) {
        try {
            String url = fareServiceUrl + "/fare/calculate";

            // Calculate duration in minutes
            Double durationMinutes = durationSeconds != null ? durationSeconds / 60.0 : 0.0;

            // Create request payload with locations
            FareRequest fareRequest = new FareRequest();
            fareRequest.setRideId(rideId);
            fareRequest.setUserId(userId);
            fareRequest.setPickupLocation(pickupLocation);
            fareRequest.setDropLocation(dropLocation);
            fareRequest.setDistanceKm(distanceKm);
            fareRequest.setDurationMinutes(durationMinutes);
            fareRequest.setPeakHour(isPeakHour());

            // Create headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Create entity with body and headers
            HttpEntity<FareRequest> entity = new HttpEntity<>(fareRequest, headers);

            System.out.println("\n=== CALLING FARE SERVICE (WITH LOCATIONS) ===");
            System.out.println("URL: " + url);
            System.out.println("Ride ID: " + rideId);
            System.out.println("Pickup: " + pickupLocation);
            System.out.println("Dropoff: " + dropLocation);
            System.out.println("Distance: " + distanceKm + " km");
            System.out.println("Duration: " + durationMinutes + " minutes");
            System.out.println("Peak Hour: " + isPeakHour());

            // Send POST request to fare service
            ResponseEntity<BillResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, BillResponse.class);

            if (response.getBody() != null) {
                System.out.println("✅ Calculated Fare: $" + response.getBody().getTotalFare());
                System.out.println("Bill ID: " + response.getBody().getBillId());
                System.out.println("=============================\n");
                return response.getBody();
            }
        } catch (Exception e) {
            System.err.println("\n❌ ERROR CALLING FARE SERVICE!");
            System.err.println("Ride ID: " + rideId);
            System.err.println("Error Message: " + e.getMessage());
            System.err.println("=============================\n");
        }
        return null;
    }

    /**
     * Determine if current time is peak hour (typically 7-10 AM or 5-8 PM)
     */
    private boolean isPeakHour() {
        int hour = LocalDateTime.now().getHour();
        return (hour >= 7 && hour < 10) || (hour >= 17 && hour < 20);
    }

    /**
     * DTO for fare request to Fare Service
     */
    public static class FareRequest {
        private String rideId;
        private Long userId;
        private String pickupLocation;
        private String dropLocation;
        private Double pickupLatitude;
        private Double pickupLongitude;
        private Double dropoffLatitude;
        private Double dropoffLongitude;
        private Double distanceKm;
        private Double durationMinutes;
        private boolean peakHour;

        public FareRequest() {}

        // Getters and Setters
        public String getRideId() { return rideId; }
        public void setRideId(String rideId) { this.rideId = rideId; }

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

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

        public Double getDistanceKm() { return distanceKm; }
        public void setDistanceKm(Double distanceKm) { this.distanceKm = distanceKm; }

        public Double getDurationMinutes() { return durationMinutes; }
        public void setDurationMinutes(Double durationMinutes) { this.durationMinutes = durationMinutes; }

        public boolean isPeakHour() { return peakHour; }
        public void setPeakHour(boolean peakHour) { this.peakHour = peakHour; }
    }

    /**
     * DTO for bill response from Fare Service
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class BillResponse {
        private String billId;
        private String rideId;
        private String routeId;
        private Double baseFare;
        private Double distanceFare;
        private Double timeFare;
        private Double surgeMultiplier;
        private Double totalFare;
        private Double distanceKm;
        private Double durationMinutes;
        private Long paymentId;
        private String paymentStatus;
        private String stripePaymentIntentId;
        private String receiptText;
        private LocalDateTime generatedAt;

        // Getters and Setters
        public String getBillId() { return billId; }
        public void setBillId(String billId) { this.billId = billId; }

        public String getRideId() { return rideId; }
        public void setRideId(String rideId) { this.rideId = rideId; }

        public String getRouteId() { return routeId; }
        public void setRouteId(String routeId) { this.routeId = routeId; }

        public Double getBaseFare() { return baseFare; }
        public void setBaseFare(Double baseFare) { this.baseFare = baseFare; }

        public Double getDistanceFare() { return distanceFare; }
        public void setDistanceFare(Double distanceFare) { this.distanceFare = distanceFare; }

        public Double getTimeFare() { return timeFare; }
        public void setTimeFare(Double timeFare) { this.timeFare = timeFare; }

        public Double getSurgeMultiplier() { return surgeMultiplier; }
        public void setSurgeMultiplier(Double surgeMultiplier) { this.surgeMultiplier = surgeMultiplier; }

        public Double getTotalFare() { return totalFare; }
        public void setTotalFare(Double totalFare) { this.totalFare = totalFare; }

        public Double getDistanceKm() { return distanceKm; }
        public void setDistanceKm(Double distanceKm) { this.distanceKm = distanceKm; }

        public Double getDurationMinutes() { return durationMinutes; }
        public void setDurationMinutes(Double durationMinutes) { this.durationMinutes = durationMinutes; }

        public Long getPaymentId() { return paymentId; }
        public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }

        public String getPaymentStatus() { return paymentStatus; }
        public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

        public String getStripePaymentIntentId() { return stripePaymentIntentId; }
        public void setStripePaymentIntentId(String stripePaymentIntentId) { this.stripePaymentIntentId = stripePaymentIntentId; }

        public String getReceiptText() { return receiptText; }
        public void setReceiptText(String receiptText) { this.receiptText = receiptText; }

        public LocalDateTime getGeneratedAt() { return generatedAt; }
        public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
    }
}
