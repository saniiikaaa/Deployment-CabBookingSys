package com.rideMgmt.dto;

/**
 * Request DTO for creating a ride
 * Supports both legacy format (address strings) and new format (coordinates)
 */
public class CreateRideRequest {
    private Long userId;    // maps to Ride.customerId
    
    // Legacy location fields (for backward compatibility)
    private String pickup;  // maps to Ride.pickupLocation (address string)
    private String dropoff; // maps to Ride.dropLocation (address string)
    
    // New location fields with GPS coordinates
    private Double pickupLatitude;
    private Double pickupLongitude;
    private Double dropoffLatitude;
    private Double dropoffLongitude;
    
    // Ride preferences
    private String rideType;        // ECONOMY, PREMIUM, SHARED
    private Double fare;            // Pre-calculated fare from frontend
    private String userEmail;       // User email for notifications

    public CreateRideRequest() {}

    public Long getUserId() { 
        return userId; 
    }
    
    public void setUserId(Long userId) { 
        this.userId = userId; 
    }

    public String getPickup() { 
        return pickup; 
    }
    
    public void setPickup(String pickup) { 
        this.pickup = pickup; 
    }

    public String getDropoff() { 
        return dropoff; 
    }
    
    public void setDropoff(String dropoff) { 
        this.dropoff = dropoff; 
    }

    public Double getPickupLatitude() {
        return pickupLatitude;
    }

    public void setPickupLatitude(Double pickupLatitude) {
        this.pickupLatitude = pickupLatitude;
    }

    public Double getPickupLongitude() {
        return pickupLongitude;
    }

    public void setPickupLongitude(Double pickupLongitude) {
        this.pickupLongitude = pickupLongitude;
    }

    public Double getDropoffLatitude() {
        return dropoffLatitude;
    }

    public void setDropoffLatitude(Double dropoffLatitude) {
        this.dropoffLatitude = dropoffLatitude;
    }

    public Double getDropoffLongitude() {
        return dropoffLongitude;
    }

    public void setDropoffLongitude(Double dropoffLongitude) {
        this.dropoffLongitude = dropoffLongitude;
    }

    public String getRideType() {
        return rideType;
    }

    public void setRideType(String rideType) {
        this.rideType = rideType;
    }

    public Double getFare() {
        return fare;
    }

    public void setFare(Double fare) {
        this.fare = fare;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }
}