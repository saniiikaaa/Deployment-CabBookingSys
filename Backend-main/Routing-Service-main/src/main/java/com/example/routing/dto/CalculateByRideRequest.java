package com.example.routing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Simple DTO for calculating route by rideId
 * Just provide the rideId and the service will fetch ride details from RideMgmtService
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalculateByRideRequest {
    
    private String rideId;  // Ride identifier - service will fetch pickup/dropoff locations from RideMgmtService
}
