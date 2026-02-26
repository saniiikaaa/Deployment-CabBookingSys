package com.payment.dto;

import com.payment.model.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse {
    
    private Long id;
    private String rideId;
    private Long userId;
    private Double amount;
    private String currency;
    private PaymentStatus status;
    private String paymentMethod;
    private String description;
    private String stripePaymentIntentId;
    private String stripeChargeId;
    private String stripeClientSecret;
    private String failureReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
