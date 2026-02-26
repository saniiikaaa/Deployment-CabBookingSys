package com.example.routing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a single waypoint on the route
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoutePoint {
    private Double latitude;
    private Double longitude;
    private String address;
    private Integer sequenceNumber;  // Order in the route
    private Long distanceFromStart;  // in meters
    private Long estimatedTimeFromStart;  // in seconds
}
