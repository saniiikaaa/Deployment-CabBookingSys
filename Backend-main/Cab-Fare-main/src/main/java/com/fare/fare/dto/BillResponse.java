package com.fare.fare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for fare calculation
 * Contains complete fare breakdown and route information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillResponse {
    // Bill information
    private String billId;
    private String rideId;
    private String routeId;  // Route ID from Routing Service
    
    // Fare breakdown
    private double baseFare;
    private double distanceFare;
    private double timeFare;
    private double surgeMultiplier;
    private double totalFare;
    
    // Distance and duration used for calculation
    private Double distanceKm;
    private Double durationMinutes;
    
    // Payment integration
    private Long paymentId;
    private String paymentStatus;
    private String stripePaymentIntentId;
    
    // Receipt and timestamp
    private String receiptText;
    private LocalDateTime generatedAt;
}



