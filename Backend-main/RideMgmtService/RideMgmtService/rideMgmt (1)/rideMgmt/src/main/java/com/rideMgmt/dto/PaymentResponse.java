package com.rideMgmt.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Payment Response DTO - received from Payment Service
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private Long id;
    private String rideId;
    private Long userId;
    private Double amount;
    private String currency;
    private String status;
    private String paymentMethod;
    private String description;
    private String stripePaymentIntentId;
    private String stripeChargeId;
    private String failureReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
