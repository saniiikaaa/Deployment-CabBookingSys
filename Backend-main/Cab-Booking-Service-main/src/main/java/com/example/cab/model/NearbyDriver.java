package com.example.cab.model;

public class NearbyDriver {
    private String id;
    private double latitude;
    private double longitude;

    public NearbyDriver() {}
    public NearbyDriver(String id, double latitude, double longitude) {
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    public String getId() { return id; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public void setId(String id) { this.id = id; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
}