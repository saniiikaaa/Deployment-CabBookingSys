package com.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RideEventDto {
    private Long rideId;
    private Long userId;
    private Long driverId;
    private String userEmail;
    private String userPhone;
    private String driverName;
    private String driverPhone;
    private String vehicleNumber;
    private String pickupLocation;
    private String dropLocation;
    private String rideStatus;
    private Double fare;
    private String eventType;
}
