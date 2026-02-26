package com.rideMgmt.dto;

public class RidePricingUpdateRequest {
    private Double distanceKm;
    private Double fare;

    public Double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(Double distanceKm) { this.distanceKm = distanceKm; }
    public Double getFare() { return fare; }
    public void setFare(Double fare) { this.fare = fare; }
}