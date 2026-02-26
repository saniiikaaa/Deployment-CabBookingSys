package com.example.cab.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DriverProfileSyncRequest {
    @NotBlank(message = "Driver ID is required")
    private String driverId;
    
    @NotBlank(message = "Car name is required")
    private String carName;
    
    @NotBlank(message = "Vehicle number is required")
    private String vehicleNumber;
    
    private Double latitude;
    private Double longitude;
    private String status;

    public DriverProfileSyncRequest() {}

    public DriverProfileSyncRequest(String driverId, String carName, String vehicleNumber, 
                                   Double latitude, Double longitude, String status) {
        this.driverId = driverId;
        this.carName = carName;
        this.vehicleNumber = vehicleNumber;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = status;
    }

    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }

    public String getCarName() { return carName; }
    public void setCarName(String carName) { this.carName = carName; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
