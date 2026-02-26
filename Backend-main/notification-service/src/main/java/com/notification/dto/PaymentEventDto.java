package com.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentEventDto {
    private Long paymentId;
    private Long rideId;
    private Long userId;
    private String userEmail;
    private String userPhone;
    private Double amount;
    private String paymentStatus;
    private String paymentMethod;
    private String transactionId;
}
