package com.example.cab.model;

import jakarta.persistence.*;

@Entity
@Table(name = "drivers")
public class DriverProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String driverId;
    
    @Column(nullable = false)
    private String carName;
    
    @Column(nullable = false)
    private String vehicleNumber;
    
    private String status;
    private double latitude;
    private double longitude;

    public DriverProfile() {}
    public DriverProfile(String driverId, String status, double latitude, double longitude) {
        this.driverId = driverId;
        this.status = status;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    public DriverProfile(String driverId, DriverStatus status, double latitude, double longitude) {
        this.driverId = driverId;
        this.status = status.toString();
        this.latitude = latitude;
        this.longitude = longitude;
    }
    public DriverProfile(String driverId, String carName, String vehicleNumber, String status, double latitude, double longitude) {
        this.driverId = driverId;
        this.carName = carName;
        this.vehicleNumber = vehicleNumber;
        this.status = status;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    
    public Long getId() { return id; }
    public String getDriverId() { return driverId; }
    public String getCarName() { return carName; }
    public String getVehicleNumber() { return vehicleNumber; }
    public String getStatus() { return status; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    
    public void setId(Long id) { this.id = id; }
    public void setDriverId(String driverId) { this.driverId = driverId; }
    public void setCarName(String carName) { this.carName = carName; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public void setStatus(String status) { this.status = status; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
}
