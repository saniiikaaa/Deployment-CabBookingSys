package com.example.routing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Shared Location Data Transfer Object
 * Used across all microservices for consistent location representation
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocationDTO {
    
    private Double latitude;
    private Double longitude;
    private String address;  // Human-readable address (optional)
    private String city;
    private String state;
    private String zipCode;
    
    /**
     * Constructor with only coordinates
     */
    public LocationDTO(Double latitude, Double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }
    
    /**
     * Constructor with coordinates and address
     */
    public LocationDTO(Double latitude, Double longitude, String address) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
    }
    
    /**
     * Validate that location has required coordinates
     */
    public boolean isValid() {
        return latitude != null && longitude != null && 
               latitude >= -90 && latitude <= 90 &&
               longitude >= -180 && longitude <= 180;
    }
}
