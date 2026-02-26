package com.rideMgmt.dto;

/**
 * Request DTO for updating ride with route information from Routing Service
 */
public class RouteUpdateRequest {
    private String routeId;
    private Long estimatedDurationSeconds;
    private Double distanceKm;

    public RouteUpdateRequest() {}

    public RouteUpdateRequest(String routeId, Long estimatedDurationSeconds, Double distanceKm) {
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
