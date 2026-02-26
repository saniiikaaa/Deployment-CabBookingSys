package com.rideMgmt.dto;

/**
 * Response DTO for Ride details
 * Used for serializing Ride information to other services (e.g., Routing Service)
 * Includes both legacy and new coordinate-based location formats
 */
public class RideDetailResponse {
    private Long id;
    private String rideId;
    private String customerId;
    private String driverId;
    
    // Location information with coordinates
    private LocationDetail pickupLocation;
    private LocationDetail dropoffLocation;
    
    // Ride metadata
    private String rideType;  // ECONOMY, PREMIUM, SHARED
    private String status;
    private Double fare;
    private Double distanceKm;
    private Long estimatedDurationSeconds;
    
    public RideDetailResponse() {}
    
    public RideDetailResponse(Long id, String customerId, String driverId,
                             Double pickupLat, Double pickupLon, String pickupAddr,
                             Double dropoffLat, Double dropoffLon, String dropoffAddr,
                             String rideType, String status, Double fare,
                             Double distanceKm, Long estimatedDurationSeconds) {
        this.id = id;
        this.customerId = customerId;
        this.driverId = driverId;
        this.pickupLocation = new LocationDetail(pickupLat, pickupLon, pickupAddr);
        this.dropoffLocation = new LocationDetail(dropoffLat, dropoffLon, dropoffAddr);
        this.rideType = rideType;
        this.status = status;
        this.fare = fare;
        this.distanceKm = distanceKm;
        this.estimatedDurationSeconds = estimatedDurationSeconds;
    }

    // Getters and Setters
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRideId() {
        return rideId;
    }

    public void setRideId(String rideId) {
        this.rideId = rideId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getDriverId() {
        return driverId;
    }

    public void setDriverId(String driverId) {
        this.driverId = driverId;
    }

    public LocationDetail getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(LocationDetail pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public LocationDetail getDropoffLocation() {
        return dropoffLocation;
    }

    public void setDropoffLocation(LocationDetail dropoffLocation) {
        this.dropoffLocation = dropoffLocation;
    }

    public String getRideType() {
        return rideType;
    }

    public void setRideType(String rideType) {
        this.rideType = rideType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getFare() {
        return fare;
    }

    public void setFare(Double fare) {
        this.fare = fare;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public Long getEstimatedDurationSeconds() {
        return estimatedDurationSeconds;
    }

    public void setEstimatedDurationSeconds(Long estimatedDurationSeconds) {
        this.estimatedDurationSeconds = estimatedDurationSeconds;
    }

    /**
     * Nested LocationDetail class for structured location response
     */
    public static class LocationDetail {
        private Double latitude;
        private Double longitude;
        private String address;
        
        public LocationDetail() {}
        
        public LocationDetail(Double latitude, Double longitude, String address) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.address = address;
        }

        public Double getLatitude() {
            return latitude;
        }

        public void setLatitude(Double latitude) {
            this.latitude = latitude;
        }

        public Double getLongitude() {
            return longitude;
        }

        public void setLongitude(Double longitude) {
            this.longitude = longitude;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }
    }
}
